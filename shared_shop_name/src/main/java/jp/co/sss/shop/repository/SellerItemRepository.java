package jp.co.sss.shop.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import jp.co.sss.shop.entity.Item;

/**
 * itemsテーブル用
 * 出品者商品用リポジトリ
 *
 * @author 宮里
 */
@Repository
public interface SellerItemRepository extends JpaRepository<Item, Integer> {
	
	/**
	 * 出品者自身が出品した商品の一覧表示で利用
	 * @param deleteFlag 削除フラグ
	 * @param description 商品説明文
	 * @return 商品エンティティのページオブジェクト
	 */
	List<Item> findByDeleteFlagAndDescriptionContainingOrderByIdDesc(Integer deleteFlag, Integer description);

}
