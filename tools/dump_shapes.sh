#!/usr/bin/env bash
# Dumps every multiblock shape for the website in N slices, one GameTest server per slice (all at once runs out of
# memory). Usage: tools/dump_shapes.sh [slices] [extra gradle args...]; output: build/multiblock_shapes.json.
set -euo pipefail
cd "$(dirname "$0")/.."
n="${1:-6}"; shift || true
rm -rf build/multiblock_shapes
for k in $(seq 1 "$n"); do
  ./gradlew runGameTestServer -Ptests=dumpMultiblockShapes -PshapeDump=@typeomega,@gtna -PshapeDumpBatch="$k/$n" "$@"
done
python3 -c "import json;d=json.load(open('build/multiblock_shapes.json'));print(len(d),'shapes')"
