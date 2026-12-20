#!/bin/sh
# Builds the Allure report from target/allure-results (downloads the Allure CLI on first run).
#
#   tools/allure-report.sh          -> target/allure-report/index.html: ONE self-contained file.
#                                      Open it straight from disk (double-click, file://), no server needed.
#                                      Same features as the served report: suites, graphs, timeline,
#                                      request/response attachments. Easy to zip/email to a client.
#   tools/allure-report.sh open     -> same, then open the file in the default browser
#   tools/allure-report.sh serve    -> classic multi-file report served on http://localhost:8899
#                                      (keeps running until Ctrl+C)
set -e
cd "$(dirname "$0")/.."

ALLURE=$(ls -d .allure/allure-*/bin/allure 2>/dev/null | head -1)
if [ -z "$ALLURE" ]; then
  ./mvnw -q -B allure:install
  ALLURE=$(ls -d .allure/allure-*/bin/allure | head -1)
fi

if [ ! -d target/allure-results ]; then
  echo "No results in target/allure-results - run ./mvnw test first." >&2
  exit 1
fi

case "$1" in
  serve)
    "$ALLURE" generate target/allure-results -o target/allure-report-server --clean
    "$ALLURE" open -p 8899 target/allure-report-server
    ;;
  *)
    "$ALLURE" generate target/allure-results -o target/allure-report --clean --single-file
    echo "Report: $(pwd)/target/allure-report/index.html"
    if [ "$1" = "open" ]; then
      open target/allure-report/index.html 2>/dev/null || xdg-open target/allure-report/index.html
    fi
    ;;
esac
