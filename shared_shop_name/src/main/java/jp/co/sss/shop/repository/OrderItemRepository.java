package jp.co.sss.shop.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jp.co.sss.shop.entity.Category;
import jp.co.sss.shop.entity.Item;
import jp.co.sss.shop.entity.OrderItem;

/**
 * order_itemsテーブル用リポジトリ
 *
 * @author System Shared
 */
public interface OrderItemRepository extends JpaRepository<OrderItem, Integer> {

	/**
	 * 売れ筋順の商品一覧表示
	 * @return 商品エンティティ
	 */
	@Query("SELECT i FROM OrderItem oi JOIN oi.item i GROUP BY i HAVING i.deleteFlag =0 ORDER BY SUM(oi.quantity) DESC")
	List<Item> findItemsOrderBySalesDesc();
	
	/**
	 * 売れ筋順の商品一覧表示(ページング)
	 * @param pageable　ページング
	 * @return　商品エンティティ
	 */
//	@Query("SELECT i FROM OrderItem oi JOIN oi.item i GROUP BY i HAVING i.deleteFlag =0 ORDER BY SUM(oi.quantity) DESC")
//	Page<Item> findItemsOrderBySalesDesc2(Pageable pageable);
	
	@Query("SELECT i FROM Item i WHERE i.deleteFlag = 0 ORDER BY (SELECT COALESCE(SUM(oi.quantity), 0) FROM OrderItem oi WHERE oi.item = i) DESC")
	Page<Item> findItemsOrderBySalesDesc2(Pageable pageable);
	
	/**
	 * カテゴリ検索の売れ筋商品一覧表示
	 * @param category　カテゴリエンティティ
	 * @param deleteFlag 削除フラグ
	 * @return 商品エンティティ
	 */
	@Query("SELECT i FROM OrderItem o JOIN o.item i GROUP BY i HAVING i.category =:category AND i.deleteFlag =:deleteFlag ORDER BY SUM(o.quantity) DESC")
	List<Item> findItemsOrderBySalesDescAndCategory(@Param("category") Category category,@Param("deleteFlag") Integer deleteFlag);
	
	
}
