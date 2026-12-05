package kr.ac.kopo.util;

import java.util.List;

/** 페이지 단위 목록 */
public class Page<T> {

	private final List<T> list;
	private final int page;
	private final int size;
	private final long total;

	public Page(List<T> list, int page, int size, long total) {
		this.list = list;
		this.page = page;
		this.size = size;
		this.total = total;
	}

	public List<T> getList() {
		return list;
	}

	public int getPage() {
		return page;
	}

	public long getTotal() {
		return total;
	}

	public int getTotalPages() {
		return (int) Math.max(1, (total + size - 1) / size);
	}

	public boolean isHasPrev() {
		return page > 1;
	}

	public boolean isHasNext() {
		return page < getTotalPages();
	}
}
