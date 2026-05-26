#!/bin/bash
# ──────────────────────────────────────────────────────────────
# Inventory Management System – Build & Run Script
# Usage:  chmod +x run.sh && ./run.sh
# ──────────────────────────────────────────────────────────────

set -e

SRC_DIR="src"
OUT_DIR="out"
MAIN_CLASS="inventory.Main"

echo "=========================================="
echo "  Inventory Management System – Build     "
echo "=========================================="

# 1. Compile
echo "[1/2] Compiling sources..."
mkdir -p "$OUT_DIR"
find "$SRC_DIR" -name "*.java" | xargs javac -d "$OUT_DIR"
echo "      Compilation successful."

# 2. Run
echo "[2/2] Launching application..."
echo "=========================================="
java -cp "$OUT_DIR" "$MAIN_CLASS"
