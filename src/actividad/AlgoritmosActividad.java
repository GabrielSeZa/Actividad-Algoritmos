package actividad; 


import java.util.Arrays;
import java.util.Random;

public class AlgoritmosActividad {

    static final int ROWS = 1000;
    static final int COLS = 1000;
    static final int MIN = -10000;
    static final int MAX =  10000;

    public static void main(String[] args) {
        int[][] matrix = generarMatriz(ROWS, COLS, MIN, MAX, 12345L);
        int[] data = aplanar(matrix);

        int x = data[data.length / 2];
        int negX = -x;

        System.out.println("N = " + data.length);
        imprimirInfoMaquina();

        // BUSQUEDAS
        medirBusqueda("Secuencial (x)", () -> busquedaSecuencial(data, x));
        medirBusqueda("Secuencial (-x)", () -> busquedaSecuencial(data, negX));

        int[] sortedForSearch = Arrays.copyOf(data, data.length);
        Arrays.sort(sortedForSearch);

        medirBusqueda("Binaria (x)", () -> busquedaBinaria(sortedForSearch, x));
        medirBusqueda("Binaria (-x)", () -> busquedaBinaria(sortedForSearch, negX));

        medirBusqueda("Interpolacion (x)", () -> busquedaInterpolacion(sortedForSearch, x));
        medirBusqueda("Interpolacion (-x)", () -> busquedaInterpolacion(sortedForSearch, negX));

        // ORDENAMIENTOS
        int smallN = 50_000;
        int[] sample = Arrays.copyOf(data, smallN);

        medirOrdenamiento("Bubble sort (50k)", sample, AlgoritmosActividad::bubbleSort);
        medirOrdenamiento("Insertion sort (50k)", sample, AlgoritmosActividad::insertionSort);

        medirOrdenamiento("Merge sort (1M)", data, AlgoritmosActividad::mergeSort);
        medirOrdenamiento("Shell sort (1M)", data, AlgoritmosActividad::shellSort);
        medirOrdenamiento("Counting sort (1M)", data, arr -> countingSort(arr, MIN, MAX));
        medirOrdenamiento("Radix sort (1M)", data, AlgoritmosActividad::radixSortSigned);

        // PROBLEMA 2
        int K = 42;
        System.out.println("\n--- Problema 2: contar pares con suma K = " + K + " ---");
        medirProblema("Generica O(n^2) (50k)", Arrays.copyOf(data, 50_000), K, AlgoritmosActividad::contarParesSumaK_N2);
        medirProblema("Optimizada O(n) (1M)", data, K, (arr, k) -> contarParesSumaK_OptimizadaPorRango(arr, k, MIN, MAX));
    }

    // MATRIZ
    static int[][] generarMatriz(int rows, int cols, int min, int max, long seed) {
        Random r = new Random(seed);
        int[][] m = new int[rows][cols];
        int bound = max - min + 1;
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                m[i][j] = r.nextInt(bound) + min;
            }
        }
        return m;
    }

    static int[] aplanar(int[][] m) {
        int rows = m.length, cols = m[0].length;
        int[] a = new int[rows * cols];
        int idx = 0;
        for (int[] row : m) {
            for (int v : row) a[idx++] = v;
        }
        return a;
    }

    // BUSQUEDAS
    static int busquedaSecuencial(int[] a, int x) {
        for (int i = 0; i < a.length; i++) if (a[i] == x) return i;
        return -1;
    }

    static int busquedaBinaria(int[] aOrdenado, int x) {
        int lo = 0, hi = aOrdenado.length - 1;
        while (lo <= hi) {
            int mid = lo + ((hi - lo) >>> 1);
            int v = aOrdenado[mid];
            if (v == x) return mid;
            if (v < x) lo = mid + 1;
            else hi = mid - 1;
        }
        return -1;
    }

    static int busquedaInterpolacion(int[] aOrdenado, int x) {
        int lo = 0, hi = aOrdenado.length - 1;

        while (lo <= hi && x >= aOrdenado[lo] && x <= aOrdenado[hi]) {
            int loVal = aOrdenado[lo];
            int hiVal = aOrdenado[hi];
            if (hiVal == loVal) {
                return (loVal == x) ? lo : -1;
            }
            long num = (long)(x - loVal) * (hi - lo);
            long den = (hiVal - loVal);
            int pos = lo + (int)(num / den);

            int v = aOrdenado[pos];
            if (v == x) return pos;
            if (v < x) lo = pos + 1;
            else hi = pos - 1;
        }
        return -1;
    }

    // ORDENAMIENTOS
    static void bubbleSort(int[] a) {
        int n = a.length;
        boolean swapped;
        for (int i = 0; i < n - 1; i++) {
            swapped = false;
            for (int j = 0; j < n - 1 - i; j++) {
                if (a[j] > a[j + 1]) {
                    int tmp = a[j]; a[j] = a[j + 1]; a[j + 1] = tmp;
                    swapped = true;
                }
            }
            if (!swapped) break;
        }
    }

    static void insertionSort(int[] a) {
        for (int i = 1; i < a.length; i++) {
            int key = a[i];
            int j = i - 1;
            while (j >= 0 && a[j] > key) {
                a[j + 1] = a[j];
                j--;
            }
            a[j + 1] = key;
        }
    }

    static void mergeSort(int[] a) {
        int[] aux = new int[a.length];
        mergeSortRec(a, aux, 0, a.length - 1);
    }

    static void mergeSortRec(int[] a, int[] aux, int lo, int hi) {
        if (lo >= hi) return;
        int mid = lo + ((hi - lo) >>> 1);
        mergeSortRec(a, aux, lo, mid);
        mergeSortRec(a, aux, mid + 1, hi);

        int i = lo, j = mid + 1, k = lo;
        while (i <= mid && j <= hi) {
            aux[k++] = (a[i] <= a[j]) ? a[i++] : a[j++];
        }
        while (i <= mid) aux[k++] = a[i++];
        while (j <= hi) aux[k++] = a[j++];
        for (int t = lo; t <= hi; t++) a[t] = aux[t];
    }

    static void shellSort(int[] a) {
        int n = a.length;
        for (int gap = n / 2; gap > 0; gap /= 2) {
            for (int i = gap; i < n; i++) {
                int temp = a[i];
                int j = i;
                while (j >= gap && a[j - gap] > temp) {
                    a[j] = a[j - gap];
                    j -= gap;
                }
                a[j] = temp;
            }
        }
    }

    static void countingSort(int[] a, int min, int max) {
        int k = max - min + 1;
        int[] count = new int[k];
        for (int v : a) count[v - min]++;

        int idx = 0;
        for (int i = 0; i < k; i++) {
            int c = count[i];
            int val = i + min;
            while (c-- > 0) a[idx++] = val;
        }
    }

    static void radixSortSigned(int[] a) {
        int n = a.length;
        int[] neg = new int[n];
        int[] pos = new int[n];
        int ni = 0, pi = 0;
        for (int v : a) {
            if (v < 0) neg[ni++] = -v;
            else pos[pi++] = v;
        }

        neg = Arrays.copyOf(neg, ni);
        pos = Arrays.copyOf(pos, pi);

        radixSortNonNegative(neg);
        radixSortNonNegative(pos);

        int idx = 0;
        for (int i = neg.length - 1; i >= 0; i--) a[idx++] = -neg[i];
        for (int v : pos) a[idx++] = v;
    }

    static void radixSortNonNegative(int[] a) {
        if (a.length == 0) return;
        int max = 0;
        for (int v : a) if (v > max) max = v;

        int exp = 1;
        int n = a.length;
        int[] output = new int[n];

        while (max / exp > 0) {
            int[] count = new int[10];
            for (int v : a) count[(v / exp) % 10]++;
            for (int i = 1; i < 10; i++) count[i] += count[i - 1];

            for (int i = n - 1; i >= 0; i--) {
                int v = a[i];
                int d = (v / exp) % 10;
                output[--count[d]] = v;
            }

            System.arraycopy(output, 0, a, 0, n);
            exp *= 10;
        }
    }

    // PROBLEMA 2
    static long contarParesSumaK_N2(int[] a, int K) {
        long count = 0;
        for (int i = 0; i < a.length; i++) {
            for (int j = i + 1; j < a.length; j++) {
                if (a[i] + a[j] == K) count++;
            }
        }
        return count;
    }

    static long contarParesSumaK_OptimizadaPorRango(int[] a, int K, int min, int max) {
        int range = max - min + 1;
        int[] freq = new int[range];

        long pares = 0;
        for (int v : a) {
            int complemento = K - v;
            if (complemento >= min && complemento <= max) {
                pares += freq[complemento - min];
            }
            freq[v - min]++;
        }
        return pares;
    }

    // MEDICION
    interface SearchTask { int run(); }
    interface SortTask { void run(int[] arr); }
    interface PairTask { long run(int[] arr, int K); }

    static void medirBusqueda(String nombre, SearchTask task) {
        System.gc();
        long memBefore = usedMem();
        long t0 = System.nanoTime();
        int idx = task.run();
        long t1 = System.nanoTime();
        long memAfter = usedMem();
        System.out.printf("%s -> idx=%d | tiempo=%.3f ms | memΔ=%d KB%n",
                nombre, idx, (t1 - t0) / 1e6, (memAfter - memBefore) / 1024);
    }

    static void medirOrdenamiento(String nombre, int[] base, SortTask sorter) {
        int[] arr = Arrays.copyOf(base, base.length);
        System.gc();
        long memBefore = usedMem();
        long t0 = System.nanoTime();
        sorter.run(arr);
        long t1 = System.nanoTime();
        long memAfter = usedMem();

        boolean ok = estaOrdenado(arr);
        System.out.printf("%s -> ok=%s | tiempo=%.3f ms | memΔ=%d KB%n",
                nombre, ok, (t1 - t0) / 1e6, (memAfter - memBefore) / 1024);
    }

    static void medirProblema(String nombre, int[] arr, int K, PairTask task) {
        System.gc();
        long memBefore = usedMem();
        long t0 = System.nanoTime();
        long res = task.run(arr, K);
        long t1 = System.nanoTime();
        long memAfter = usedMem();
        System.out.printf("%s -> pares=%d | tiempo=%.3f ms | memΔ=%d KB%n",
                nombre, res, (t1 - t0) / 1e6, (memAfter - memBefore) / 1024);
    }

    static boolean estaOrdenado(int[] a) {
        for (int i = 1; i < a.length; i++) if (a[i - 1] > a[i]) return false;
        return true;
    }

    static long usedMem() {
        Runtime rt = Runtime.getRuntime();
        return rt.totalMemory() - rt.freeMemory();
    }

    // INFO PC
    static void imprimirInfoMaquina() {
        System.out.println("---- Caracteristicas del ordenador / entorno ----");
        System.out.println("OS: " + System.getProperty("os.name") + " " + System.getProperty("os.version"));
        System.out.println("Arquitectura: " + System.getProperty("os.arch"));
        System.out.println("Java: " + System.getProperty("java.version"));
        System.out.println("CPU cores (Runtime): " + Runtime.getRuntime().availableProcessors());
        long maxMemMB = Runtime.getRuntime().maxMemory() / (1024 * 1024);
        System.out.println("Max heap (aprox): " + maxMemMB + " MB");
        System.out.println("------------------------------------------------");
    }
}
