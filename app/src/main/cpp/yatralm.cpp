#include <jni.h>
#include "llama.h"
#include <memory>
#include <vector>
#include <mutex>
#include <algorithm>

static jint runModel(JNIEnv *env, jobject self, jstring path,
                     jbyteArray prompt, jint limit, jstring adapterPath) {
    static std::once_flag init;
    std::call_once(init, [] { llama_backend_init(); });
    auto callback = env->GetMethodID(env->GetObjectClass(self), "piece", "([B)Z");
    if (!callback) return -1;
    auto mp = llama_model_default_params();
    mp.n_gpu_layers = 0;
    const char *file = env->GetStringUTFChars(path, nullptr);
    if (!file) return -1;
    std::unique_ptr<llama_model, decltype(&llama_model_free)> model(
        llama_model_load_from_file(file, mp), llama_model_free);
    env->ReleaseStringUTFChars(path, file);
    if (!model) return -1;
    const auto *vocab = llama_model_get_vocab(model.get());
    int length = env->GetArrayLength(prompt);
    std::vector<char> bytes(length);
    env->GetByteArrayRegion(prompt, 0, length, reinterpret_cast<jbyte*>(bytes.data()));
    std::vector<llama_token> tokens(2048);
    int n = llama_tokenize(vocab, bytes.data(), length, tokens.data(), tokens.size(), true, true);
    if (n <= 0 || n + limit > 2048) return -2;
    auto cp = llama_context_default_params();
    cp.n_ctx = 2048;
    cp.n_batch = 256;
    cp.n_ubatch = 128;
    cp.n_threads = cp.n_threads_batch = 3;
    std::unique_ptr<llama_adapter_lora, decltype(&llama_adapter_lora_free)> adapter(
        nullptr, llama_adapter_lora_free);
    if (adapterPath) {
        const char *name = env->GetStringUTFChars(adapterPath, nullptr);
        if (!name) return -4;
        adapter.reset(llama_adapter_lora_init(model.get(), name));
        env->ReleaseStringUTFChars(adapterPath, name);
        if (!adapter) return -4;
    }
    std::unique_ptr<llama_context, decltype(&llama_free)> ctx(
        llama_init_from_model(model.get(), cp), llama_free);
    if (!ctx) return -3;
    if (adapter) {
        auto *handle = adapter.get();
        float scale = 1.f;
        if (llama_set_adapters_lora(ctx.get(), &handle, 1, &scale)) return -4;
    }
    std::unique_ptr<llama_sampler, decltype(&llama_sampler_free)> sampler(
        llama_sampler_init_greedy(), llama_sampler_free);
    auto emit = [&](const char *data, int size) {
        auto chunk = env->NewByteArray(size);
        if (!chunk) return false;
        if (size) env->SetByteArrayRegion(chunk, 0, size, reinterpret_cast<const jbyte*>(data));
        bool more = env->CallBooleanMethod(self, callback, chunk);
        env->DeleteLocalRef(chunk);
        return !env->ExceptionCheck() && more;
    };
    for (int i = 0; i < n; i += 256) {
        if (!emit(nullptr, 0)) return 0;
        if (llama_decode(ctx.get(), llama_batch_get_one(tokens.data()+i, std::min(256, n-i)))) return -3;
    }
    for (int i = 0; i < limit; ++i) {
        auto id = llama_sampler_sample(sampler.get(), ctx.get(), -1);
        if (llama_vocab_is_eog(vocab, id)) return i;
        char buf[1024];
        int size = llama_token_to_piece(vocab, id, buf, sizeof(buf), 0, false);
        if (size < 0) return -3;
        if (!emit(buf, size)) return i;
        if (i+1 < limit && llama_decode(ctx.get(), llama_batch_get_one(&id, 1))) return -3;
    }
    return limit;
}

extern "C" JNIEXPORT jint JNICALL
Java_com_yatra_ai_local_NativeBridge_generate(JNIEnv *env, jobject self, jstring path,
                                              jbyteArray prompt, jint limit) {
    return runModel(env, self, path, prompt, limit, nullptr);
}

extern "C" JNIEXPORT jint JNICALL
Java_com_yatra_ai_local_NativeBridge_generateWithAdapter(JNIEnv *env, jobject self, jstring path,
                                              jbyteArray prompt, jint limit, jstring adapter) {
    return adapter ? runModel(env, self, path, prompt, limit, adapter) : -4;
}
