package jp.co.sss.shop.controller.client.user;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import jakarta.servlet.http.HttpSession;
import jp.co.sss.shop.bean.UserBean;
import jp.co.sss.shop.entity.User;
import jp.co.sss.shop.form.UserForm;
import jp.co.sss.shop.repository.UserRepository;
import jp.co.sss.shop.util.Constant;

@Controller
public class ClientUserDeleteController {

	/**
	 * 会員情報 リポジトリ
	 */
	@Autowired
	UserRepository userRepository;

	/**
	 * セッション
	 */
	@Autowired
	HttpSession session;
	
	/**
	 * 会員情報削除確認処理
	 * @author 福地
	 * @param id 削除対象ID
	 * @return "redirect:/client/user/delete/check" 削除確認画面 表示
	 */
	@PostMapping("/client/user/delete/check")
	public String deleteCheck() {

//		//セッションスコープより入力情報を取り出す
//		UserForm userForm = (UserForm) session.getAttribute("userForm");
////		if (userForm == null) {

			UserBean loginUser = (UserBean) session.getAttribute("user");
			
//			if (loginUser == null) {
//				return "redirect:/login";
//			}


			User user = userRepository.findByIdAndDeleteFlag(loginUser.getId(), Constant.NOT_DELETED);
			
			if (user == null) {
				return "redirect:/syserror";
			}
			
			// 初期表示用フォーム情報の生成
			UserForm userForm = new UserForm();
			//削除対象の情報をuserFormにコピー
			BeanUtils.copyProperties(user, userForm);

			//削除入力フォームをセッションに保持
			session.setAttribute("userForm", userForm);

//		}
		// 削除確認画面　表示
		return "redirect:/client/user/delete/check";
	}
	
	/**
	 * 確認画面　表示処理
	 *
	 * @author 福地
	 * @param model Viewとの値受渡し
	 * @return "admin/user/delete_check" 確認画面 表示
	 */
	@RequestMapping(path = "/client/user/delete/check", method = RequestMethod.GET)
	public String updateInput(Model model) {

		//セッションから入力フォーム取得
		UserForm userForm = (UserForm) session.getAttribute("userForm");

		// 入力フォーム情報を画面表示設定
		model.addAttribute("userForm", userForm);

		BindingResult result = (BindingResult) session.getAttribute("result");
		if (result != null) {
			//セッションにエラー情報がある場合、エラー情報を画面表示設定
			model.addAttribute("org.springframework.validation.BindingResult.userForm", result);
			session.removeAttribute("result");
		}
		
		// 削除確認画面　表示
		return "client/user/delete_check";
	}

	/**
	 * 会員情報削除完了処理
	 *
	 * @author 福地
	 * @return "redirect:/admin/user/delete/complete" 会員情報 削除完了画面へ
	 */
	@RequestMapping(path = "/client/user/delete/complete", method = RequestMethod.POST)
	public String deleteComplete() {

		// セッションから削除対象フォーム情報を取得
		UserForm userForm = (UserForm) session.getAttribute("userForm");
		if (userForm == null) {
			// セッション情報がない場合、エラー
			return "redirect:/syserror";
		}
		// 削除対象の会員情報を取得
		User user = userRepository.findByIdAndDeleteFlag(userForm.getId(), Constant.NOT_DELETED);

		// 削除フラグを立てる
		user.setDeleteFlag(Constant.DELETED);

		// 会員情報を保存
		userRepository.save(user);

		// セッションの削除対象情報を削除
		session.removeAttribute("userForm");
		session.invalidate(); 


		// 削除完了画面　表示処理
		return "redirect:/client/user/delete/complete";
	}

	/**
	 * 会員情報削除完了処理
	 *
	 * @author 福地
	 * @return "admin/user/delete_complete" 会員情報 削除完了画面へ
	 */
	@RequestMapping(path = "/client/user/delete/complete", method = RequestMethod.GET)
	public String deleteCompleteFinish() {

		return "client/user/delete_complete";
	}
}
