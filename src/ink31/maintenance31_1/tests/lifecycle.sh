set -eu
mkdir -p test-session
javac -cp jclasses -encoding UTF-8 -d test-session tests/session/*.java
python3 tests/session/sessions.py
