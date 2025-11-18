# Лабораторная работа 12: Fork/Join Framework

**Студент:** Сорокин Александр Александрович  
**Группа:** КИ  
**Дата:** 18.11.2025

## Описание работы
Цель: изучить Fork/Join Framework и реализовать три задания:
1. Параллельное суммирование массива (RecursiveTask<Long>)
2. Параллельный поиск файлов по расширению (RecursiveAction)
3. Параллельная сортировка слиянием (RecursiveTask<int[]>)

## Структура проекта
```
Lab12_ForkJoin/
└── src/
├── task1/
│ └── ArraySumTask.java
├── task2/
│ └── FileSearchTask.java
├── task3/
│ └── MergeSortTask.java
└── README.md
```

## Краткое описание заданий и реализации

### Задание 1: Параллельное суммирование массива
- Использован класс `ArraySumTask` наследующий `RecursiveTask<Long>`.
- Порог (THRESHOLD) = 100 000 элементов.
- Для выполнения использован `ForkJoinPool.commonPool()`.
- Измерение времени через `System.nanoTime()`.

### Задание 2: Параллельный поиск файлов
- Использован класс `FileSearchTask` наследующий `RecursiveAction`.
- Результаты сохраняются в `ConcurrentLinkedQueue<String>` (потокобезопасно).
- В проект добавлен метод `createTestDirectory` который создаёт тестовую структуру файлов для демонстрации.

### Задание 3: Параллельная сортировка слиянием
- Использован класс `MergeSortTask` наследущий `RecursiveTask<int[]>`.
- Порог (THRESHOLD) = 10 000.
- Сравнение с `Arrays.sort()` и проверка корректности сортировки.
## Примеры вывода

**Задание 1:**

![](/screen/task1_img.png)


**Задание 2:**

![](/screen/task2_img.png)

**Задание 3:**

![](/screen/task3_img.png)

## Инструкция по компиляции и запуску

Из корня проекта (там, где находится папка `src`) выполните:

```bash
# Компиляция
javac -d out src/task1/ArraySumTask.java src/task2/FileSearchTask.java src/task3/MergeSortTask.java

# Запуск задания 1
java -cp out task1.ArraySumTask

# Запуск задания 2
java -cp out task2.FileSearchTask

# Запуск задания 3
java -cp out task3.MergeSortTask
