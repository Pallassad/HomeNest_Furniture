//---------------------------- MAIN ----------------------------//
//  Filename		:	AbstractFacade.java
//  Purpose			:	Lop cha dung chung cho moi Facade: create /
//						edit / remove / find / findAll / findRange /
//						count
//  Create date		:	09/11/2026
//  Author			:	Nhom 6
//  Version			:	1.0
//  Copyright		:	HomeNest - CUSC Mekong Delta Aptech, Nhom 6

package com.furniture.session;

import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import java.util.List;


/**
 * Lớp cha dùng chung cho mọi Facade: create / edit / remove / find / findAll /
 * findRange / count.
 * Nghiệp vụ riêng (kiểm tra tồn kho, đổi trạng thái đơn...) viết thêm trong
 * Facade con hoặc Service riêng.
 * @author Nhom 6
 */
public abstract class AbstractFacade<T> {

	private final Class<T> entityClass;

	/**
	 * Khởi tạo với lớp entity cần quản lý.
	 * @author Nhom 6
	 * @param entityClass lớp entity
	 */
	protected AbstractFacade(Class<T> entityClass) {
		this.entityClass = entityClass;
	}

	protected abstract EntityManager getEntityManager();

	/**
	 * Thêm mới một entity.
	 * @author Nhom 6
	 * @param entity entity cần thêm
	 */
	public void create(T entity) {
		getEntityManager().persist(entity);
	}

	/**
	 * Cập nhật một entity.
	 * @author Nhom 6
	 * @param entity entity đã sửa
	 * @return entity sau khi cập nhật
	 */
	public T edit(T entity) {
		return getEntityManager().merge(entity);
	}

	/**
	 * Xóa một entity.
	 * @author Nhom 6
	 * @param entity entity cần xóa
	 */
	public void remove(T entity) {
		EntityManager em = getEntityManager();
		em.remove(em.contains(entity) ? entity : em.merge(entity));
	}

	/**
	 * Tìm entity theo khóa chính.
	 * @author Nhom 6
	 * @param id khóa chính
	 * @return entity tìm thấy, hoặc null
	 */
	public T find(Object id) {
		return getEntityManager().find(entityClass, id);
	}

	/**
	 * Lấy tất cả entity.
	 * @author Nhom 6
	 * @return danh sách entity
	 */
	public List<T> findAll() {
		CriteriaQuery<T> cq = getEntityManager().getCriteriaBuilder()
				.createQuery(entityClass);
		cq.select(cq.from(entityClass));
		return getEntityManager().createQuery(cq).getResultList();
	}

	/**
	 * Phân trang: range = {từ, đến} (không gồm "đến"). VD trang 2, 10
	 * dòng: new int[]{10, 20}
	 * @author Nhom 6
	 * @param range {đầu, cuối} của đoạn cần lấy
	 * @return danh sách bản ghi trong đoạn
	 */
	public List<T> findRange(int[] range) {
		CriteriaQuery<T> cq = getEntityManager().getCriteriaBuilder()
				.createQuery(entityClass);
		cq.select(cq.from(entityClass));
		return getEntityManager().createQuery(cq)
				.setMaxResults(range[1] - range[0])
				.setFirstResult(range[0])
				.getResultList();
	}

	/**
	 * Đếm số entity.
	 * @author Nhom 6
	 * @return tổng số bản ghi
	 */
	public int count() {
		CriteriaQuery<Long> cq = getEntityManager().getCriteriaBuilder()
				.createQuery(Long.class);
		Root<T> rt = cq.from(entityClass);
		cq.select(getEntityManager().getCriteriaBuilder().count(rt));
		return getEntityManager().createQuery(cq).getSingleResult().intValue();
	}
}
