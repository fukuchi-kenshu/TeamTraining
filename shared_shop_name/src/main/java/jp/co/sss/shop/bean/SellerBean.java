package jp.co.sss.shop.bean;
/**
 * 出品者登録クラス
 *
 * @author 安里
 */
public class SellerBean {
	/**
	 * 会員名(出品者)
	 */
	private String name;
	
	/**
	 * 会員登録用パスワード
	 */
	private String registPassword;
	
	/**
	 * 会員名(出品者)の取得
	 * @return 会員名(出品者)
	 */
	public String getName() {
		return name;
	}
	
	/**
	 * 会員名(出品者)のセット
	 * @param name 会員名(出品者)
	 */
	public void setName(String name) {
		this.name = name;
	}
	
	/**
	 * 会員登録用パスワードの取得
	 * @return 会員登録用パスワード
	 */
	public String getRegistPassword() {
		return registPassword;
	}
	
	/**
	 * 会員登録用パスワードのセット
	 * @param registPassword 会員登録用パスワード
	 */
	public void setRegistPassword(String registPassword) {
		this.registPassword = registPassword;
	}
}
