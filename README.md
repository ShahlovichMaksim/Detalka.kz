# Detalka — маркетплейс автозапчастей

Android-приложение для покупки автозапчастей: каталог с поиском и фильтрами, избранное, корзина и оформление заказов. Курсовая работа по дисциплине «Разработка мобильных приложений».

## Для чего приложение

Покупатель находит нужную запчасть по названию, артикулу, бренду или модели авто, фильтрует каталог по марке машины и разделу (тормоза, фильтры, подвеска и т. д.), добавляет в избранное и корзину и оформляет заказ с адресом доставки. Администратор добавляет запчасти в каталог прямо из приложения.

## Возможности

- Регистрация и вход по email и паролю (Firebase Authentication)
- Каталог запчастей с поиском и фильтрами по марке авто и разделу
- Карточка запчасти: фото, бренд, артикул, совместимость, описание, наличие
- Избранное
- Корзина с изменением количества, оформление заказа
- История заказов
- Админ-режим: добавление запчастей, загрузка демо-данных
- Раздел «О приложении»

## Технологии

Kotlin, Jetpack Compose (Material 3), Navigation Compose, Coil, Firebase Authentication, Cloud Firestore. minSdk 26, targetSdk 34.

## Скриншоты

| Вход | Регистрация | Каталог | Фильтры |
|---|---|---|---|
| <img src="screenshots/login.jpg" width="180"> | <img src="screenshots/register.jpg" width="180"> | <img src="screenshots/catalog.jpg" width="180"> | <img src="screenshots/filter-audi.jpg" width="180"> |

| Разделы | Карточка запчасти | Избранное | Корзина |
|---|---|---|---|
| <img src="screenshots/brakes.jpg" width="180"> | <img src="screenshots/part-details.jpg" width="180"> | <img src="screenshots/favorites.jpg" width="180"> | <img src="screenshots/cart.jpg" width="180"> |

| Оформление заказа | История заказов | Профиль администратора | О приложении |
|---|---|---|---|
| <img src="screenshots/order.jpg" width="180"> | <img src="screenshots/orders.jpg" width="180"> | <img src="screenshots/profile.jpg" width="180"> | <img src="screenshots/about.jpg" width="180"> |

## Запуск

1. Открой папку проекта в Android Studio.
2. Создай проект в [Firebase Console](https://console.firebase.google.com), добавь Android-приложение с пакетом `kz.detalka.market`.
3. Скачай `google-services.json` и положи в папку `app/`.
4. В Firebase включи Authentication → Email/Password и создай базу Firestore. Правила возьми из файла `firestore.rules`.
5. Запусти приложение (Run), зарегистрируйся.
6. Чтобы стать админом, в Firestore открой документ `users/<твой uid>` и поменяй поле `role` на `admin`. После этого в профиле появится «Управление каталогом».

## Сборка APK

Build → Build Bundle(s) / APK(s) → Build APK(s). Файл появится в `app/build/outputs/apk/debug/app-debug.apk`. Готовый APK лежит во вкладке Releases.

## Автор

Шахлович Максим Константинович
