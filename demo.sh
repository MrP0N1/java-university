#!/usr/bin/env bash
set -euo pipefail
cd -- "$(dirname -- "$0")"

if [[ "$(uname -s)" == Darwin ]] && jdk21=$(/usr/libexec/java_home -v 21 2>/dev/null); then
    export JAVA_HOME="$jdk21"
    export PATH="$JAVA_HOME/bin:$PATH"
fi

if [[ ${1:-} == env ]]; then
    java -version
    mvn -B -Dstyle.color=never -version | awk '/^Apache Maven/ { print $1, $2, $3 }'
    exit
fi

case ${1:-} in
    1) module=practice-01-store ;;
    2) module=practice-02-transactions ;;
    3) module=practice-03-calculator ;;
    4) module=practice-04-orders ;;
    5) module=practice-05-automaton ;;
    *) printf 'Використання: %s env | {1|2|3|4|5} [test]\n' "$0" >&2; exit 2 ;;
esac

if [[ ${2:-} == test ]]; then
    test_module=$module
    if [[ $module == practice-04-orders ]]; then
        test_module="$module/threads"
    fi
    mvn -B -ntp -Dstyle.color=never -pl "$test_module" -am test |
        awk '/Running ua\.|\[INFO\] Tests run:|BUILD SUCCESS|BUILD FAILURE|\[ERROR\]/ && !seen[$0]++ { print }'
    exit
fi

classes="$module/target/classes"
case $module in
    practice-01-store)
        demo_history=$(mktemp -d)
        trap 'rm -f "$demo_history/orders.properties"; rmdir "$demo_history"' EXIT
        java -cp "$classes" ua.edu.java.shop.HelloWorld
        printf '7\nелектроніка\n2\n1\n2\n2\n4\n1\n3\n5\n6\n0\n' |
            java -cp "$classes" ua.edu.java.shop.Main "$demo_history/orders.properties"
        echo "Новий запуск з тією самою історією:"
        printf '6\n0\n' |
            java -cp "$classes" ua.edu.java.shop.Main "$demo_history/orders.properties"
        ;;
    practice-02-transactions)
        java -cp "$classes" ua.edu.java.finance.Main |
            awk '/^Загальний баланс:/ { report=1 } report { print }'
        ;;
    practice-03-calculator)
        for example in '9 2 /' '9 0 /' 'text 2 +' 'NaN 2 +'; do
            printf '\nВхідні дані: %s\n' "$example"
            printf '%s\n' "$example" | java -cp "$classes" ua.edu.java.calculator.Main
        done
        ;;
    practice-04-orders)
        java --module-path "$module/storage/target/classes:$module/processing/target/classes:$module/threads/target/classes:$module/threads/target/dependency" \
            --add-modules ALL-MODULE-PATH -m ua.edu.java.orders.threads/ua.edu.java.orders.threads.Main
        ;;
    practice-05-automaton)
        java -cp "$classes" ua.edu.java.automaton.Main abcTESTabc abcTES TTEST TETEST abc
        ;;
esac
