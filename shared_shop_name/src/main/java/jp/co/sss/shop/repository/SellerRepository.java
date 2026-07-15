package jp.co.sss.shop.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import jp.co.sss.shop.entity.User;
/**
 * usersテーブル
 *出品者用リポジトリ
 *
 * @author 安里
 */
@Repository
public interface SellerRepository extends JpaRepository<User, Integer>{

}
