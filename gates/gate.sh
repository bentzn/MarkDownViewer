#!/bin/bash

# Runs Maven for a gate. Author Claude/bentzn
#
# A gate cannot write to the motherspace, so pom.xml and src are copied to
# the gate's scratch directory and Maven runs there. What the server's
# dependency cache lacks, Maven fetches through the server's download proxy.
# The arguments are passed to Maven.
#
# usage: bash gates/gate.sh <maven argument> ...

set -eu

: "${SUPERUSERPP_ROOT:?SUPERUSERPP_ROOT is not set; this script is for gates}"
: "${SUPERUSERPP_SCRATCH:?SUPERUSERPP_SCRATCH is not set; this script is for gates}"

cd "$(dirname "$0")/.."

DIR_WORK="$SUPERUSERPP_SCRATCH/work"
rm -rf "$DIR_WORK"
mkdir -p "$DIR_WORK"
cp -r pom.xml src "$DIR_WORK/"

cd "$DIR_WORK"
exec mvn --batch-mode \
    -Dmaven.repo.local="$SUPERUSERPP_SCRATCH/m2" \
    -Dmaven.repo.local.tail="$SUPERUSERPP_ROOT/cache/m2" \
    "$@"
