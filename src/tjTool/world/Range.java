package tjTool.world;

import arc.func.*;
import arc.struct.Seq;
import tjTool.func.ForCons;

@SuppressWarnings("unused")
public final class Range {

    public static void forRange(int to, Intc cons) {
        forRange(0, to, 1, cons);
    }

    public static void forRange(int from, int to, Intc cons) {
        forRange(from, to, 1, cons);
    }

    public static void forRange(int from, int to, int step, Intc cons) {
        if (step == 0) throw new StackOverflowError("Step can not be 0.");
        for (int idx = from; idx < to; idx += step)
            cons.get(idx);
    }

    public static <T> void forEach(Seq<T> arr, ForCons<T> cons) {
        for (int idx = 0; idx < arr.size; idx += 1)
            cons.get(idx, arr.get(idx));
    }

    public static <T> void forEach(T[] arr, ForCons<T> cons) {
        for (int idx = 0; idx < arr.length; idx += 1)
            cons.get(idx, arr[idx]);
    }

    public static <T> void forEach(T[] arr, Boolf<T> pred, ForCons<T> cons) {
        for (int idx = 0; idx < arr.length; idx += 1)
            if (pred.get(arr[idx]))
                cons.get(idx, arr[idx]);
    }

    public static <T> void forEach(T[] arr, Boolf<T> pred, Cons<T> cons) {
        for (T it : arr)
            if (pred.get(it))
                cons.get(it);
    }

    public static <T> void forEach(T[] arr, Cons<T> cons) {
        for (T it : arr)
            cons.get(it);
    }

    public static <T> boolean forFind(T[] arr, Boolf<T> pred, Cons<T> cons) {
        for (T it : arr)
            if (pred.get(it)) {
                cons.get(it);
                return true;
            }
        return false;
    }

    public static void forEach(int[] arr, Intc2 cons) {
        for (int idx = 0; idx < arr.length; idx += 1)
            cons.get(idx, arr[idx]);
    }

}
