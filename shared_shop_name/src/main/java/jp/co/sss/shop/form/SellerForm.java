package jp.co.sss.shop.form;

import java.io.Serializable;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 出品者情報のフォーム
 *
 * @author 安里
 * 
 * TIPS 入力チェックアノテーションのmessage属性に"{messages.propertiesで指定した名前}"と記述することができます。
 * 
 */
public class SellerForm implements Serializable {
	/**
	 * 出品者用ユーザーネーム
	 */
	@NotBlank
	@Size(min = 1, max = 30, message = "{text.maxsize.message}")
	@Pattern(regexp = "^((?!(出品者)).)*$", message = "{sellerRegist.textpattern.message}")
	private String name;
	
	/**
	 * 出品者用パスワード
	 */
	@NotBlank
	@Pattern(regexp = "^[a-zA-z0-9]+$")
	@Pattern(regexp = "qweQWE123", message = "{sellerRegist.passPattern.message}")
	private String registPassword;
	
	/**
	 * 出品者用ユーザーネームの取得
	 * @return 出品者用ユーザーネーム
	 */
	public String getName() {
		return name;
	}
	
	/**
	 * 出品者用ユーザーネームのセット
	 * @param name 出品者用ユーザーネーム
	 */
	public void setName(String name) {
		this.name = name;
	}
	
	/**
	 * 出品者用パスワードの取得
	 * @return 出品者用パスワード
	 */
	public String getRegistPassword() {
		return registPassword;
	}
	
	/**
	 * 出品者用パスワードのセット
	 * @param password 出品者用パスワード
	 */
	public void setRegistPassword(String registPassword) {
		this.registPassword = registPassword;
	}
}
