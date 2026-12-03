# Практичні роботи з Java

В IntelliJ IDEA відкрийте кореневий `pom.xml` як Maven-проєкт і виберіть JDK 21 для проєкту та Maven. Потрібні Java 21 і Maven 3.9. Обробник анотацій Lombok налаштований у `pom.xml`.

| Робота | Каталог | Тема |
| --- | --- | --- |
| 1 | [practice-01-store](practice-01-store) | Консольний магазин, Lombok, пошук та історія |
| 2 | [practice-02-transactions](practice-02-transactions) | Аналіз CSV і звіт про витрати |
| 3 | [practice-03-calculator](practice-03-calculator) | Калькулятор і обробка винятків |
| 4 | [practice-04-orders](practice-04-orders) | Модулі Java, узагальнення й потоки |
| 5 | [practice-05-automaton](practice-05-automaton) | Скінченний автомат для підрядка `TEST` |

## Збирання та перевірка

```bash
# На macOS, якщо встановлено кілька JDK
export JAVA_HOME="$(/usr/libexec/java_home -v 21)"
export PATH="$JAVA_HOME/bin:$PATH"

mvn -B -ntp clean verify
./demo.sh env
./demo.sh 1
./demo.sh 2
./demo.sh 3
./demo.sh 4
./demo.sh 5
./demo.sh 5 test
```

Після збирання запуски `./demo.sh` відтворюють демонстраційні сценарії. Для інтерактивного запуску ПР1 і ПР3 відкрийте відповідний `Main.java` та скористайтеся кнопкою Run. ПР1 зберігає історію замовлень у файлі `order-history.properties` або за шляхом із першого аргументу. Фінансовий аналізатор ПР2 читає [навчальний CSV із презентації](https://informer.com.ua/dut/java/pr2.csv), копію якого включено як ресурс. У конфігурації запуску ПР2 можна вказати шлях або URL до CSV і місяць у форматі `yyyy-MM`. ПР4 обробляє замовлення в пулі з трьох потоків, тому порядок рядків між запусками може різнитися.
