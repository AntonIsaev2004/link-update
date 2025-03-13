# Link Tracker

Приложение для отслеживания обновлений контента по ссылкам.
При появлении новых событий отправляется уведомление в Telegram.

Проект написан на `Java 23` с использованием `Spring Boot 3`.

Проект состоит из 2-х приложений:
* Bot
* Scrapper

[//]: # (Для работы требуется БД `PostgreSQL`. Присутствует опциональная зависимость на `Kafka`.)

Для запуска проекта вам необходимо:
* создать [телеграм бота](https://docs.radist.online/radist.online-docs/nashi-produkty/radist-web/podklyucheniya/telegram-bot/instrukciya-po-sozdaniyu-i-nastroiki-bota-v-botfather)
* зарегистрировать ваше приложение на [StackApps](http://stackapps.com/apps/oauth/register)
* получить ключ, секрет и токен после регистрации (или можно воспользоваться кодом классов [AuthController](./scrapper/src/main/java/backend/academy/scrapper/controller/AuthController.java) и [GetAccessToken](./scrapper/src/main/java/backend/academy/scrapper/service/GetAccessToken.java))
* получить токен [github](https://ru.stackoverflow.com/questions/1379428/%D0%9A%D0%B0%D0%BA-%D1%81%D0%BE%D0%B7%D0%B4%D0%B0%D1%82%D1%8C-%D1%82%D0%BE%D0%BA%D0%B5%D0%BD-%D0%BF%D0%B5%D1%80%D1%81%D0%BE%D0%BD%D0%B0%D0%BB%D1%8C%D0%BD%D0%BE%D0%B3%D0%BE-%D0%B4%D0%BE%D1%81%D1%82%D1%83%D0%BF%D0%B0-%D0%BD%D0%B0-github)
* поместить все эти данные в переменные окружения с такими именами

|         Имя переменной         |
|--------------------------------|
| TELEGRAM_TOKEN=ваше значение   |
| GITHUB_TOKEN=ваше значение     |
| SO_TOKEN_KEY=ваше значение     |
| SO_ACCESS_TOKEN=ваше значение  |
| SO_CLIENT_SECRET=ваше значение |

Для дополнительной справки: [HELP.md](./HELP.md)
