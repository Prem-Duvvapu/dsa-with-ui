#!/usr/bin/env python3
"""Compare prior all-approach normalized manifests; refuses missing/extra rows."""
import gzip, hashlib, json, pathlib, sys
if len(sys.argv) != 3:
    raise SystemExit("Usage: compare-snapshots.py BEFORE AFTER")
before, after = map(pathlib.Path, sys.argv[1:])
a = json.loads((before / "manifest.json").read_text())
b = json.loads((after / "manifest.json").read_text())
for folder, manifest in ((before, a), (after, b)):
    for key, record in manifest["records"].items():
        raw = gzip.decompress((folder / (key + ".json.gz")).read_bytes())
        assert len(raw) == record["normalizedBytes"], (folder, key, "length")
        assert hashlib.sha256(raw).hexdigest() == record["sha256"], (folder, key, "digest")
missing = sorted(set(a["records"]) - set(b["records"]))
extra = sorted(set(b["records"]) - set(a["records"]))
changed = sorted(k for k in a["records"].keys() & b["records"].keys() if a["records"][k] != b["records"][k])
result = {"passed": a == b, "beforeApproaches": a["availableApproaches"],
          "afterApproaches": b["availableApproaches"], "payloads": len(a["records"]),
          "missing": missing, "extra": extra, "changed": changed}
print(json.dumps(result, indent=2))
raise SystemExit(0 if result["passed"] else 1)
