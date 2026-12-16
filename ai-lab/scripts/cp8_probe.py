"""Offline synthetic PEFT conversion for the desktop CPU test. Run from project root."""
import json
import os
import runpy
from pathlib import Path
import shutil
import sys
import tempfile

import torch
from safetensors.torch import save_file


def main():
    root = Path(".gradle").resolve()
    torch.manual_seed(42)
    layers = {"mlp.down_proj": (6144, 2048), "mlp.up_proj": (2048, 6144),
              "mlp.gate_proj": (2048, 6144), "self_attn.q_proj": (2048, 4096),
              "self_attn.k_proj": (2048, 512), "self_attn.v_proj": (2048, 512),
              "self_attn.o_proj": (2048, 2048)}
    weights = {}
    for name, (inputs, outputs) in layers.items():
        key = f"base_model.model.model.language_model.layers.3.{name}.lora_"
        weights[key+"A.weight"] = torch.randn(16, inputs)*1e-4
        weights[key+"B.weight"] = torch.randn(outputs, 16)*1e-4
    with tempfile.TemporaryDirectory(dir=root) as folder:
        p = Path(folder)
        config = dict(base_model_name_or_path="Qwen/Qwen3.5-2B", r=16, lora_alpha=32,
                      peft_type="LORA", target_modules=[n.split(".")[-1] for n in layers])
        (p/"adapter_config.json").write_text(json.dumps(config))
        save_file(weights, str(p/"adapter_model.safetensors"))
        out = p/"probe.gguf"
        os.environ["HF_HUB_OFFLINE"] = "1"
        sys.path.insert(0, str(root/"llama"))
        sys.argv = list(map(str, [root/"llama/convert_lora_to_gguf.py", "--base",
                                  root/"cp8-base", "--outfile", out, "--outtype", "f16", p]))
        runpy.run_path(sys.argv[0], run_name="__main__")
        shutil.copyfile(out, root/"cp8-probe.gguf")


if __name__ == "__main__":
    main()
