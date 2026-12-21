# Sakura YouTube — исходный проект

Нежно-розовая Android-оболочка для мобильной версии YouTube.

## Важно
Это стартовый проект-клиент на базе Android WebView, а не официальный клиент YouTube.
Он открывает https://m.youtube.com/. Если провайдер или сеть блокирует YouTube,
само приложение не снимает блокировку и не включает VPN/прокси автоматически.
Для доступа без VPN нужен разрешённый и доступный сетевой маршрут; не вводите пароль
Google в сторонних окнах и проверяйте адрес youtube.com.

## Сборка
Проект собирается автоматически через GitHub Actions. Открой вкладку Actions,
выбери workflow «Build Sakura YouTube APK» и запусти Run workflow.
Готовый APK появится в Artifacts.

Требования: JDK 17, Android SDK Platform 35, Android Gradle Plugin 8.7.3,
Gradle 8.9. Минимум Android 6.0 (API 23).

Приложение запрашивает только разрешение INTERNET. Авторизация и подписки зависят
от поддержки мобильного сайта YouTube внутри WebView.
