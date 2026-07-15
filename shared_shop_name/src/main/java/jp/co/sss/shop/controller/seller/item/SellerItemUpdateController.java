package jp.co.sss.shop.controller.seller.item;

import java.sql.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jp.co.sss.shop.bean.UserBean;
import jp.co.sss.shop.entity.Category;
import jp.co.sss.shop.entity.Item;
import jp.co.sss.shop.form.ItemForm;
import jp.co.sss.shop.repository.CategoryRepository;
import jp.co.sss.shop.repository.ItemRepository;
import jp.co.sss.shop.service.BeanTools;
import jp.co.sss.shop.service.UploadFileService;
import jp.co.sss.shop.util.Constant;

/**
 * 商品管理 商品変更機能(出品者)のコントローラクラス
 *
 * @author 宮里
 */
@Controller
public class SellerItemUpdateController {

	/**
	 * 商品情報
	 */
	@Autowired
	ItemRepository itemRepository;

	/**
	 * カテゴリ情報
	 */
	@Autowired
	CategoryRepository categoryRepository;

	/**
	 * セッション
	 */
	@Autowired
	HttpSession session;

	/**
	 * ファイルアップロードサービス
	 */
	@Autowired
	UploadFileService upfileService;

	/**
	 * Entity、Form、Bean間のデータコピーサービス
	 */
	@Autowired
	BeanTools beanTools;
	
	/**
	 * 変更入力画面　初期表示処理(POST)
	 * 
	 * @param id 変更対象ID
	 * @return "redirect:/seller/item/update/input" 変更入力画面　表示処理
	 */
	@PostMapping( "/seller/item/update/input/{id}")
	public String updateInputInit(@PathVariable Integer id) {

		//セッションスコープより入力情報を取り出す
		ItemForm itemForm = (ItemForm) session.getAttribute("itemForm");

		if (itemForm == null) {
			// セッション情報がない場合、詳細画面からの遷移と判断し初期値を準備

			// 変更対象の情報を取得
			Item item = itemRepository.findByIdAndDeleteFlag(id, Constant.NOT_DELETED);

			if (item == null) {
				// 対象が無い場合、エラー
				return "redirect:/syserror";
			}

			// 初期表示用フォーム情報の生成しIDで取得した値を入力フォーム情報としてセット
			itemForm = beanTools.copyEntityToItemForm(item);
			//変更入力フォームをセッションに保持
			session.setAttribute("itemForm", itemForm);
			
		}

		// 変更入力画面　表示処理
		return "redirect:/seller/item/update/input";

	}
	
	/**
	 * 変更入力画面　表示処理(GET)
	 *
	 * @param model Viewとの値受渡し
	 * @return "seller/item/update_input" 変更入力画面 表示
	 */
	@GetMapping("/seller/item/update/input")
	public String updateInput(Model model) {

		//セッションから入力フォーム表示情報取得
		ItemForm itemForm = (ItemForm) session.getAttribute("itemForm");
		if (itemForm == null) {
			// セッション情報がない場合、エラー
			return "redirect:/syserror";
		}

		BindingResult result = (BindingResult) session.getAttribute("result");
		if (result != null) {
			//セッションにエラー情報がある場合、エラー情報をリクエストスコープに設定
			model.addAttribute("org.springframework.validation.BindingResult.itemForm", result);
			// セッションのエラー情報を削除
			session.removeAttribute("result");
		}

		// セッションから会員氏名情報を取得
		String sellerName = ((UserBean)session.getAttribute("user")).getName();
		//Integer Id = ((UserBean)session.getAttribute("user")).getId();
		// フォームから説明文の値を取得
		String sellerDescription = itemForm.getDescription();
		// 説明文が「出品者名：{会員氏名}」で終わる場合
		if(sellerDescription.contains(" | 出品者名：")) {
			// 先頭から「出品者名：」の前までの文字列を取得
			System.out.println(sellerDescription + "a");
			sellerDescription = sellerDescription.substring(0, sellerDescription.indexOf(" | 出品者名："));
			System.out.println(sellerDescription + "b");
		}
		// 説明文をリクエストスコープに保存
		model.addAttribute("sellerDescription", sellerDescription);
		
		model.addAttribute("itemForm", itemForm);
		model.addAttribute("categories", categoryRepository.findAll());

		// 変更入力画面　表示
		return "seller/item/update_input";

	}
	
	/**
	 * 変更入力確認処理
	 *
	 * @param form 入力フォーム
	 * @param result 入力チェック結果
	 * @return 
	 *   入力値エラーあり："redirect:/seller/item/update/input" 変更入力画面　表示処理 
	 *   入力値エラーなし："redirect:/seller/item/update/check" 変更確認画面　表示処理
	 */
	@PostMapping("/seller/item/update/check")
	public String updateInputCheck(@Valid @ModelAttribute ItemForm itemform, BindingResult result) {

		//直前のセッション情報を取得
		ItemForm lastItemForm = (ItemForm) session.getAttribute("itemForm");
		if (lastItemForm == null) {
			// セッション情報が無い場合、エラー
			return "redirect:/syserror";
		}

		// セッションから会員氏名情報を取得
		String sellerName = ((UserBean)session.getAttribute("user")).getName();
		Integer Id = ((UserBean)session.getAttribute("user")).getId();
		
		// 直前のセッション情報の説明文が「出品者名：ユーザ名＃ユーザID」で終わっていた場合
		System.out.println(lastItemForm.getDescription() + "c");
		if (lastItemForm.getDescription().endsWith(" | 出品者名：" + sellerName + "#" + Id) != true) {
			
			// フォームから送信された説明文の値を取得
			String sellerDescription = itemform.getDescription();
			
			// 説明文に「出品者名：ユーザ名＃ユーザID」をつけてフォームにセット
			itemform.setDescription(sellerDescription + " | 出品者名：" + sellerName + "#" + Id);
			System.out.println("aaaaaaaaaaaaaaaa");
			
		}
		
		// 入力された情報をセッションに保持
		session.setAttribute("itemForm", itemform);

		if (result.hasErrors()) {
			// 入力値にエラーがあった場合、エラー情報をセッションに保持し、変更入力画面を表示
			session.setAttribute("result", result);
			return "redirect:/seller/item/update/input";

		}
		//ファイルアップロード処理呼び出す 戻り値 成功時:ファイル名、失敗時:null
		String imageName = upfileService.saveUploadFile(itemform.getImageFile());
		if (imageName != null) {

			// 一時的にアップロードしたファイルの名前をFormクラスにセット
			itemform.setImage(imageName);
		} else {
			// イメージが入力されなかった場合に、直前に登録されていたイメージファイルを設定しておく
			itemform.setImage(lastItemForm.getImage());
		}

		// 選択したカテゴリの名前をFormクラスにセット
		if (itemform.getCategoryId() != null) {
			Category category = categoryRepository.findById(itemform.getCategoryId()).orElse(null);
			itemform.setCategoryName(category.getName());
		}

		// 変更入力確認画面　表示処理
		return "redirect:/seller/item/update/check";
	}
	
	/**
	 * 変更確認画面　表示処理
	 *
	 * @param model Viewとの値受渡し
	 * @return "seller/item/update_check" 確認画面表示
	 */
	@GetMapping( "/seller/item/update/check")
	public String updateCheck(Model model) {
		//セッションから情報取得
		ItemForm itemForm = (ItemForm) session.getAttribute("itemForm");
		if (itemForm == null) {
			// セッション情報が無い場合、エラー
			return "redirect:/syserror";
		}

		model.addAttribute("itemForm", itemForm);

		// 変更確認画面　表示
		return "seller/item/update_check";

	}
	
	/**
	 * 変更登録、完了画面表示処理
	 * 
	 * @return "redirect:/seller/item/update/complete" 変更完了画面　表示
	 */
	@PostMapping( "/seller/item/update/complete")
	public String updateComplete() {

		//セッション保持情報から入力値再取得
		ItemForm itemForm = (ItemForm) session.getAttribute("itemForm");
		if (itemForm == null) {
			// セッション情報が無い場合、エラー
			return "redirect:/syserror";
		}

		// 変更対象の情報を取得
		Item item = itemRepository.findByIdAndDeleteFlag(itemForm.getId(), Constant.NOT_DELETED);

		if (item == null) {
			// 対象が無い場合、エラー
			return "redirect:/syserror";
		}
		
		//ログイン中の出品者名を取得
		String sellerName = ((UserBean)session.getAttribute("user")).getName();
		Integer Id = ((UserBean)session.getAttribute("user")).getId();
		
		//説明文に出品者名が含まれていなければ追記
		String sellerDescription = itemForm.getDescription();
		if (sellerDescription != null && !sellerDescription.contains(String.valueOf(Id))) {
			itemForm.setDescription(sellerDescription + " | 出品者名：" + sellerName + "#" + Id);
		}
		
		// 入力値以外の情報を一時退避
		Integer deleteFlag = item.getDeleteFlag();
		Date insertDate = item.getInsertDate();

		// 入力フォーム情報を変更用エンティティにコピー
		item = beanTools.copyItemFormToEntity(itemForm);
		// 入力値以外の情報をエンティティに設定
		item.setDeleteFlag(deleteFlag);
		item.setInsertDate(insertDate);

		// 商品情報を保存
		itemRepository.save(item);

		//セッション情報の削除
		session.removeAttribute("itemForm");

		// 変更完了画面　表示処理
		//二重送信対策のためリダイレクトを行う
		return "redirect:/seller/item/update/complete";
	}

	/**
	 * 変更完了画面　表示
	 * 
	 * @return "seller/item/update_complete"
	 */
	@GetMapping("/seller/item/update/complete")
	public String updateCompleteFinish() {
		return "seller/item/update_complete";
	}
	
}
