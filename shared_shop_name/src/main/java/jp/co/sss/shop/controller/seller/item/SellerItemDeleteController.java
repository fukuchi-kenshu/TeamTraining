package jp.co.sss.shop.controller.seller.item;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import jakarta.servlet.http.HttpSession;
import jp.co.sss.shop.entity.Item;
import jp.co.sss.shop.form.ItemForm;
import jp.co.sss.shop.repository.ItemRepository;
import jp.co.sss.shop.service.BeanTools;
import jp.co.sss.shop.util.Constant;

/**
 * 商品管理 商品削除機能(出品者)のコントローラクラス
 *
 * @author 宮里
 */
@Controller
public class SellerItemDeleteController {
	
	/**
	 * 商品情報　リポジトリ
	 */
	@Autowired
	ItemRepository itemRepository;

	/**
	 * セッション
	 */
	@Autowired
	HttpSession session;

	/**
	 * Entity、Form、Bean間のデータコピーサービス
	 */
	@Autowired
	BeanTools beanTools;
	
	/**
	 * 確認画面　表示処理
	 *
	 * @param id 削除対象ID
	 * @return "seller/item/delete_check" 削除確認画面　表示
	 */
	@PostMapping( "/seller/item/delete/check/{id}")
	public String deleteCheck(@PathVariable Integer id) {

		// 対象の商品情報を取得
		Item item = itemRepository.findByIdAndDeleteFlag(id, Constant.NOT_DELETED);

		if (item == null) {
			// 対象が無い場合、エラー
			return "redirect:/syserror";
		}

		// 取得情報から表示フォーム情報を生成
		ItemForm itemForm = beanTools.copyEntityToItemForm(item);

		// セッションに取得情報を保持
		session.setAttribute("itemForm", itemForm);

		// 削除確認画面　表示処理
		return "redirect:/seller/item/delete/check";

	}
	
	/**
	 * 削除確認画面　表示処理(GET)
	 *
	 * @param model Viewとの値受渡し
	 * @return "seller/item/delete_check" 変更入力画面 表示
	 */
	@GetMapping("/seller/item/delete/check")
	public String deleteChecjView(Model model) {

		//セッションから入力フォーム表示情報取得
		ItemForm itemForm = (ItemForm) session.getAttribute("itemForm");
		if (itemForm == null) {
			// セッション情報がない場合、エラー
			return "redirect:/syserror";
		}

		model.addAttribute("itemForm", itemForm);

		// 削除確認画面　表示
		return "seller/item/delete_check";

	}
	
	/**
	 * 削除処理、完了画面表示処理
	 *
	 * @return "redirect:/seller/item/delete/complete" 削除完了画面　表示
	 */
	@PostMapping("/seller/item/delete/complete")
	public String deleteComplete() {

		// セッションから削除対象フォーム情報を取得
		ItemForm itemForm = (ItemForm) session.getAttribute("itemForm");

		if (itemForm == null) {
			// セッション情報がない場合、エラー
			return "redirect:/syserror";
			
		}

		// 商品情報を取得
		Item item = itemRepository.findByIdAndDeleteFlag(itemForm.getId(), Constant.NOT_DELETED);

		if (item == null) {
			// 対象が無い場合、エラー
			return "redirect:/syserror";
		}

		// 削除フラグを立てる
		item.setDeleteFlag(Constant.DELETED);

		// 商品情報を保存
		itemRepository.save(item);

		// セッションの削除対象情報を削除
		session.removeAttribute("itemForm");

		// 削除完了画面　表示処理
		//二重送信対策のためリダイレクトを行う
		return "redirect:/seller/item/delete/complete";
	}
	
	/**
	 * 削除完了画面表示
	 * 
	 * @return "seller/item/delete_complete"  削除完了画面
	 */
	@GetMapping( "/seller/item/delete/complete")
	public String deleteCompleteRedirect() {

		return "seller/item/delete_complete";
	}

}
