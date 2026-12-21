NezeVisual UI 1.1.0 (Fabric, Minecraft 1.21.4)

КАК СОБРАТЬ В .JAR
1) Поставь JDK 21 и IntelliJ IDEA (Community подойдёт).
2) Самый простой путь: открой https://fabricmc.net/develop/template ,
   выбери Minecraft 1.21.4, скачай пустой шаблон и распакуй.
   Затем замени в нём папку "src" на папку "src" из этого архива
   (build.gradle / gradle.properties из шаблона оставь, если gradle у него новее).
   Либо открой эту папку целиком в IntelliJ, если у тебя есть Gradle 8.12+.
3) Запусти в терминале:   gradlew build
4) Готовый мод будет в  build/libs/*.jar.
5) Нужен ещё Fabric API в папке mods.

УПРАВЛЕНИЕ
Right Shift - открыть/закрыть меню (клавишу можно сменить в Управлении).
Тащи заголовок окна, чтобы переместить. Настройки хранятся в config/nezevisual.json.

СБОРКА ЧЕРЕЗ GITHUB (без установки Java)
1) Создай репозиторий на github.com, загрузи в него ВСЕ файлы из этого архива (вместе с папкой .github).
2) Вкладка Actions -> дождись зелёной галочки у "build".
3) Открой запуск, внизу в Artifacts скачай NezeVisual-UI, внутри будет .jar.
