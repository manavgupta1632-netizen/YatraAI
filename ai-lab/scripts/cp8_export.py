"""Stage the CP8 PEFT files privately without executing archive contents."""
import hashlib
import json
from pathlib import Path
import shutil
import sys
import tarfile
import tempfile


def stage(archive, private):
    run = json.loads((private / "cp8-run.json").read_text(encoding="utf-8-sig"))
    if run["status"] != "succeeded" or run["model"] != "Qwen/Qwen3.5-2B":
        raise ValueError("Unexpected run")
    with archive.open("rb") as stream:
        digest = hashlib.file_digest(stream, "sha256").hexdigest()
    dest = private / ("cp8-adapter-" + digest[:12])
    with tempfile.TemporaryDirectory(dir=private) as tmp, archive.open("rb") as stream:
        if stream.peek(4)[:4] == bytes.fromhex("28b52ffd"):
            import zstandard
            stream = zstandard.ZstdDecompressor().stream_reader(stream)
        return unpack(stream, tmp, dest, run, digest)


def unpack(stream, tmp, dest, run, digest):
    with tarfile.open(fileobj=stream, mode="r|*") as tar:
        root = Path(tmp)
        limits = {"adapter_config.json": 1048576, "adapter_model.safetensors": 1024**3}
        parents = set()
        for item in tar:
            name = Path(item.name).name
            if name not in limits:
                continue
            if not item.isfile() or not 0 < item.size <= limits[name]:
                raise ValueError("Invalid adapter archive member")
            parents.add(Path(item.name).parent)
            with tar.extractfile(item) as src, (root / name).open("xb") as out:
                shutil.copyfileobj(src, out)
        if len(parents) != 1 or not all((root / n).is_file() for n in limits):
            raise ValueError("Expected one complete PEFT adapter")
        cfg = json.loads((root / "adapter_config.json").read_text(encoding="utf8"))
        best = run["best_hyperparams"]
        print({k: cfg.get(k) for k in ("base_model_name_or_path", "peft_type", "r", "lora_alpha", "target_modules")})
        if (cfg.get("base_model_name_or_path") not in (run["model"], "togethercomputer/Qwen3.5-2B")
                or cfg.get("peft_type") != "LORA" or cfg.get("r") != best["lora_r"]
                or cfg.get("lora_alpha") != best["lora_alpha"]
                or set(cfg["target_modules"]) != set(best["lora_trainable_modules"].split(","))):
            raise ValueError("Adapter differs from winning recipe")
        (root / "archive.sha256").write_text(digest + "\n", encoding="ascii")
        root.rename(dest)
    return dest


if __name__ == "__main__":
    print(stage(Path(sys.argv[1]), Path(__file__).resolve().parents[1] / "private"))
