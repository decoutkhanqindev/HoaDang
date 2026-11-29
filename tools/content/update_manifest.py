import hashlib
import json
import pathlib
import sys

pack = pathlib.Path(sys.argv[1] if len(sys.argv) > 1 else "core/content/src/commonMain/composeResources/files/content")
manifest_path = pack / "manifest.json"
manifest = json.loads(manifest_path.read_text(encoding="utf-8"))
manifest["files"] = [
    {"name": entry["name"], "sha256": hashlib.sha256((pack / entry["name"]).read_bytes()).hexdigest()}
    for entry in manifest["files"]
]
manifest_path.write_bytes((json.dumps(manifest, ensure_ascii=False, indent=2) + "\n").encode("utf-8"))
print("updated", manifest_path, len(manifest["files"]), "files")
