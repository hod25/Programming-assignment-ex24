
package test;

import java.util.concurrent.RecursiveTask;

public class Q2 extends RecursiveTask<Integer> {
	private final int[] arr;
	private final int start, end;

	// בנאי ראשי - לכל המערך
	public Q2(int[] arr) {
		this(arr, 0, arr.length);
	}

	// בנאי פנימי - לתת מערך
	private Q2(int[] arr, int start, int end) {
		this.arr = arr;
		this.start = start;
		this.end = end;
	}

	@Override
	protected Integer compute() {
		int len = end - start;
		if (len == 1) {
			return arr[start] % 2 == 0 ? 1 : 0;
		}
		int mid = start + len / 2;
		Q2 left = new Q2(arr, start, mid);
		Q2 right = new Q2(arr, mid, end);
		right.fork();
		int leftResult = left.compute();
		int rightResult = right.join();
		return leftResult + rightResult;
	}
}
