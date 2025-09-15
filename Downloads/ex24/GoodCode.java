
package test;

import java.util.List;

public class GoodCode {

	public static int getNum(List<Point2D> ps) {
		java.util.HashMap<String, Integer> map = new java.util.HashMap<>();
		for (Point2D p : ps) {
			String key = p.x + "," + p.y;
			map.put(key, map.getOrDefault(key, 0) + 1);
		}
		int max = 0;
		for (int count : map.values()) {
			if (count > max) max = count;
		}
		return max;
	}



}
