package org.example;

import java.util.Locale;
import java.util.Random;
import java.util.Arrays;
import java.io.FileWriter;
import java.io.IOException;

public class Main {

    public static void main(String[] args) throws IOException {

        Random rnd = new Random(47);    // seed для воспроизводимости
        int N = 10000;                      // количество элементов


        // Пункт 2. создаём массив из 10000 случайных целых чисел
        int[] arr = new int[N];
        for (int i = 0; i < N; i++) {
            arr[i] = rnd.nextInt(100_000);
        }
        System.out.println();
        System.out.println("Создан массив из " + N + " случайных чисел\n");

        AVLTree tree = new AVLTree(); // Создаём пустое АВЛ-дерево


        // Пункт 3. вставка всех элементов с замерами
        long[] insertOps = new long[N];     // количество операций для каждой вставки
        long[] insertTime = new long[N];    // время каждой вставки в наносекундах

        for (int i = 0; i < N; i++) {
            long start = System.nanoTime();
            tree.insert(arr[i]);
            insertTime[i] = System.nanoTime() - start;
            insertOps[i] = tree.getOperations();
        }

        // Сохраняем ВСЕ данные вставки
        try (FileWriter fw = new FileWriter("insert_10000.csv")) {
            fw.write("Index,Value,Time_ns,Operations\n");
            for (int i = 0; i < N; i++) {
                fw.write(i + "," + arr[i] + "," + insertTime[i] + "," + insertOps[i] + "\n");
            }
        } catch (IOException e) {
            System.out.println("Ошибка при сохранении insert_10000.csv: " + e.getMessage());
        }
        System.out.println("1.Вставка завершена. Все добавления сохранены в insert_10000.csv\n");


        // Пункт 4. поиск 100 случайных элементов
        long[] searchOps = new long[100];
        long[] searchTime = new long[100];
        int[] searchValues = new int[100];

        for (int i = 0; i < 100; i++) {
            int index = rnd.nextInt(N);
            searchValues[i] = arr[index];

            long start = System.nanoTime();
            tree.search(searchValues[i]);
            searchTime[i] = System.nanoTime() - start;
            searchOps[i] = tree.getOperations();
        }

        try (FileWriter fw = new FileWriter("search_100.csv")) {
            fw.write("Index,Value,Time_ns,Operations\n");
            for (int i = 0; i < 100; i++) {
                fw.write(i + "," + searchValues[i] + "," + searchTime[i] + "," + searchOps[i] + "\n");
            }
        } catch (IOException e) {
            System.out.println("Ошибка при сохранении search_100.csv: " + e.getMessage());
        }
        System.out.println("2.Поиск завершён. Поиски сохранены в search_100.csv\n");


        // Пункт 5. удаление 1000 случайных элементов
        int[] shuffled = Arrays.copyOf(arr, N); // Копируем массив и перемешиваем. Первые 1000 будут уникальными
        for (int i = N - 1; i > 0; i--) {
            int j = rnd.nextInt(i + 1);
            int temp = shuffled[i];
            shuffled[i] = shuffled[j];
            shuffled[j] = temp;
        }

        long[] deleteOps = new long[1000];
        long[] deleteTime = new long[1000];

        for (int i = 0; i < 1000; i++) {
            long start = System.nanoTime();
            tree.delete(shuffled[i]);
            deleteTime[i] = System.nanoTime() - start;
            deleteOps[i] = tree.getOperations();
        }

        // Сохраняем все данные удаления
        try (FileWriter fw = new FileWriter("delete_1000.csv")) {
            fw.write("Index,Value,Time_ns,Operations\n");
            for (int i = 0; i < 1000; i++) {
                fw.write(i + "," + shuffled[i] + "," + deleteTime[i] + "," + deleteOps[i] + "\n");
            }
        } catch (IOException e) {
            System.out.println("Ошибка при сохранении delete_1000.csv: " + e.getMessage());
        }

        System.out.println("3.Удаление завершено. Удаления сохранены в delete_1000.csv\n");


        // Пункт 6. расчёт и вывод средних значений

        // Вычисление среднего количества операций для каждой операции(добавление, поиск, удаление)
        double insertAvgOps = average(insertOps);
        double searchAvgOps = average(searchOps);
        double deleteAvgOps = average(deleteOps);

        // Вычисление среднего времени для каждой операции
        double insertAvgTime = average(insertTime);
        double searchAvgTime = average(searchTime);
        double deleteAvgTime = average(deleteTime);


        try (FileWriter fw = new FileWriter("results.csv")) {
            fw.write("Operation,Count,AvgTime_ns,AvgOps\n");
            fw.write("Insert," + N + "," + (long) insertAvgTime + "," + insertAvgOps + "\n");
            fw.write("Search," + 100 + "," + (long) searchAvgTime + "," + searchAvgOps + "\n");
            fw.write("Delete," + 1000 + "," + (long) deleteAvgTime + "," + deleteAvgOps + "\n");
        } catch (IOException e) {
            System.out.println("Ошибка при сохранении results.csv: " + e.getMessage());
        }
        System.out.println("Результаты(средние значения времени и кол-во операций) сохранены в results.csv");


        // Дополнительное сравнение роста для доказательства O(log n)
        int[] sizes = {1000, 2000, 5000, 10000};

        try (FileWriter fw = new FileWriter("growth.csv")) {
            fw.write("N,log2N,SearchAvgOps,InsertAvgOps,DeleteAvgOps\n");

            for (int size : sizes) {
                // Создаём массив нужного размера
                int[] testArr = new int[size];
                for (int i = 0; i < size; i++) {
                    testArr[i] = rnd.nextInt(100_000);
                }

                AVLTree testTree = new AVLTree();

                long totalInsertOps = 0;            // Вставляем и замеряем среднее
                for (int i = 0; i < size; i++) {
                    testTree.insert(testArr[i]);
                    totalInsertOps += testTree.getOperations();
                }
                double avgInsert = (double) totalInsertOps / size;

                long totalSearchOps = 0;
                for (int i = 0; i < 100; i++) {         // Ищем 100 элементов и замеряем среднее
                    testTree.search(testArr[rnd.nextInt(size)]);
                    totalSearchOps += testTree.getOperations();
                }
                double avgSearch = (double) totalSearchOps / 100;

                long totalDeleteOps = 0;
                for (int i = 0; i < 100; i++) {               // Удаляем 100 элементов и замеряем среднее
                    testTree.delete(testArr[rnd.nextInt(size)]);
                    totalDeleteOps += testTree.getOperations();
                }
                double avgDelete = (double) totalDeleteOps / 100;

                double logN = Math.log(size) / Math.log(2);


                fw.write(size + "," + String.format(Locale.US, "%.1f", logN) + ","
                        + avgSearch + "," + avgInsert + "," + avgDelete + "\n");
            }

        } catch (IOException e) {
            System.out.println("Ошибка при сохранении growth.csv: " + e.getMessage());
        }
    }

    private static double average(long[] arr) {
        long sum = 0;
        for (long v : arr) {
            sum += v;
        }
        return (double) sum / arr.length;
    }




}




