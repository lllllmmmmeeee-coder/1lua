package unluac.util;

import java.util.ArrayList;
import java.util.Collections;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class Stack<T> {
    private final ArrayList<T> data = new ArrayList<>();

    public boolean isEmpty() {
        return this.data.isEmpty();
    }

    public T peek() {
        ArrayList<T> arrayList = this.data;
        return arrayList.get(arrayList.size() - 1);
    }

    public T pop() {
        ArrayList<T> arrayList = this.data;
        return arrayList.remove(arrayList.size() - 1);
    }

    public void push(T t) {
        if (this.data.size() > 65536) {
            throw new IndexOutOfBoundsException("Trying to push more than 65536 items!");
        }
        this.data.add(t);
    }

    public void reverse() {
        Collections.reverse(this.data);
    }

    public int size() {
        return this.data.size();
    }

    public T peek(int i) {
        ArrayList<T> arrayList = this.data;
        return arrayList.get((arrayList.size() - 1) - i);
    }
}
