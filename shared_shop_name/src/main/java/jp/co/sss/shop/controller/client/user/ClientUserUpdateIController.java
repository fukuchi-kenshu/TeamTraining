package jp.co.sss.shop.controller.client.user;

import java.sql.Date;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jp.co.sss.shop.bean.UserBean;
import jp.co.sss.shop.entity.User;
import jp.co.sss.shop.form.UserForm;
import jp.co.sss.shop.repository.UserRepository;
import jp.co.sss.shop.util.Constant;

@Controller
public class ClientUserUpdateIController {
	
	@Autowired
	UserRepository userRepository;

	/**
	 * セッション
	 */
	@Autowired
	HttpSession session;
	

	/**
	 * 入力画面　初期表示処理(POST)
	 * 
	 * @author 福地
	 * @param id 変更対象ID
	 * @return "redirect:/admin/user/update/input" 入力録画面　表示処理
	 */
	@PostMapping("/client/user/update/input")
	public String updateInputInit() {

		//セッションスコープより入力情報を取り出す
		UserForm userForm = (UserForm) session.getAttribute("userForm");
		if (userForm == null) {

			UserBean loginUser = (UserBean) session.getAttribute("user");
			
			if (loginUser == null) {
				return "redirect:/login";
			}


			User user = userRepository.findByIdAndDeleteFlag(loginUser.getId(), Constant.NOT_DELETED);
			
			if (user == null) {
				return "redirect:/syserror";
			}
			
			// 初期表示用フォーム情報の生成
			userForm = new UserForm();
			//変更対象の情報をuserFormにコピー
			BeanUtils.copyProperties(user, userForm);

			//変更入力フォームをセッションに保持
			session.setAttribute("userForm", userForm);

		}

		//変更入力画面　表示処理
		return "redirect:/client/user/update/input";

	}
	
	/**
	 * 入力画面　表示処理
	 *
	 * @author 福地 安里
	 * @param model Viewとの値受渡し
	 * @return "admin/user/update_input" 変更入力画面 表示
	 */
	@GetMapping("/client/user/update/input")
	public String updateInput(Model model) {

		//セッションから入力フォーム取得
		UserForm userForm = (UserForm) session.getAttribute("userForm");

		// 入力フォーム情報を画面表示設定
		model.addAttribute("userForm", userForm);
		
		// フォームから会員氏名の値を取得
		String sellerName = userForm.getName();
		
		// 会員氏名が「(出品者)」で終わる場合
		if(sellerName.endsWith("(出品者)") == true ) {
			// 先頭から「(出品者)」の前までの文字列を取得
			sellerName = sellerName.substring(0, sellerName.indexOf("(出品者)"));
		}
		// 会員氏名をリクエストスコープに保存
		model.addAttribute("sellerName", sellerName);

		BindingResult result = (BindingResult) session.getAttribute("result");
		if (result != null) {
			//セッションにエラー情報がある場合、エラー情報を画面表示設定
			model.addAttribute("org.springframework.validation.BindingResult.userForm", result);
			session.removeAttribute("result");
		}

		//変更入力画面　表示
		return "client/user/update_input";

	}

	/**
	 * 変更確認処理
	 * @author 福地 安里
	 * @param form 入力フォーム
	 * @param result 入力チェック結果
	 * @return 
	 *   入力値エラーあり："redirect:/admin/user/update/input" 変更入力画面へ 
	 *   入力値エラーなし："redirect:/admin/user/update/check" 変更確認画面へ
	 */
	@PostMapping("/client/user/update/check")
	public String updateInputCheck(@Valid @ModelAttribute UserForm form, BindingResult result) {

		//直前のセッション情報を取得
		UserForm lastUserForm = (UserForm) session.getAttribute("userForm");
		if (lastUserForm == null) {
			// セッション情報が無い場合、エラー
			return "redirect:/syserror";
		}
		
		// 直前のセッション情報の会員氏名が「(出品者)」で終わっていた場合
		if (lastUserForm.getName().endsWith("(出品者)") == true ) {
			// フォームから送信された会員氏名の値を取得
			String name = form.getName();
			// 会員氏名に「(出品者)」をつけてフォームにセット
			form.setName(name + "(出品者)");
		}
		
		// 入力フォーム情報をセッションに保持
		session.setAttribute("userForm", form);

		// 入力値にエラーがあった場合、入力画面に戻る
		if (result.hasErrors()) {

			session.setAttribute("result", result);

			//変更入力画面　表示処理
			return "redirect:/client/user/update/input";

		}

		//変更確認画面　表示処理
		return "redirect:/client/user/update/check";
	}

	/**
	 * 確認画面　表示処理
	 * @author 福地
	 * @param model Viewとの値受渡し
	 * @return "admin/user/update_check" 確認画面表示
	 */
	@GetMapping("/client/user/update/check")
	public String updateCheck(Model model) {
		//セッションから入力フォーム情報取得
		UserForm userForm = (UserForm) session.getAttribute("userForm");

		//入力フォーム情報をスコープへ設定
		model.addAttribute("userForm", userForm);

		// 変更確認画面　表示
		return "client/user/update_check";

	}

	/**
	 * 変更登録、完了画面表示処理
	 *
	 * @return "redirect:/admin/user/update/complete" 変更完了画面　表示へ
	 */
	@PostMapping("/client/user/update/complete")
	public String updateComplete() {


		//セッション保持情報から入力値再取得
		UserForm userForm = (UserForm) session.getAttribute("userForm");
		
		if (userForm == null) {
			// セッション情報が無い場合、エラー
			return "redirect:/client/user/update/complete";
		}

		// 変更対象情報を取得
		User user = userRepository.findByIdAndDeleteFlag(userForm.getId(), Constant.NOT_DELETED);

		Integer deleteFlag = user.getDeleteFlag();
		Date insertDate = user.getInsertDate();
		Integer authority = user.getAuthority();

		// 入力フォーム情報を変更用エンティティに設定
		BeanUtils.copyProperties(userForm, user);

		// 入力値以外の項目を設定
		user.setDeleteFlag(deleteFlag);
		user.setInsertDate(insertDate);
		user.setAuthority(authority);

		// 情報を保存
		userRepository.save(user);

		// ログインユーザ情報変更の場合、セッション保存ユーザ情報を更新
		UserBean loginUser = (UserBean)session.getAttribute("user") ; 
		if (loginUser.getId() == userForm.getId()) {
			loginUser.setName(userForm.getName()) ;
		}
		session.setAttribute("user", loginUser) ;
		
		//セッション情報の削除
		session.removeAttribute("userForm");

		// 変更完了画面　表示処理
		//二重送信防止のためリダイレクトを行う
		return "redirect:/client/user/update/complete";
	}

	/**
	 * 変更完了画面　表示
	 * @author 福地
	 * @return "client/user/update_complete"
	 */
	@GetMapping("/client/user/update/complete")
	public String updateCompleteFinish() {
		
		return "client/user/update_complete";
	}
	
}
