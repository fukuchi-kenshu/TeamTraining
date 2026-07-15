package jp.co.sss.shop.controller.seller.user;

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
import jp.co.sss.shop.form.SellerForm;
import jp.co.sss.shop.repository.UserRepository;

/**
 * 出品者管理 出品者登録機能(出品者)のコントローラクラス
 *
 * @author 安里
 */
@Controller
public class SellerUserRegistController {
	/**
	 * 会員情報
	 */
	@Autowired
	UserRepository userRepository;
	
	/**
	 * セッション情報
	 */
	@Autowired
	HttpSession session;
	
	/**
	 * 出品者登録 入力処理
	 * 
	 * @param id 会員id
	 * @param model リクエストスコープ
	 * @return "seller/regist/regist_input" 出品者登録入力画面
	 */
	@GetMapping("/seller/user/regist")
	public String sellerUserRegist(@ModelAttribute SellerForm sellerForm, Model model) {
		//セッションから会員ID情報を取得
		Integer id = ((UserBean) session.getAttribute("user")).getId();
		//会員IDで主キー検索
		User user = userRepository.getReferenceById(id);
		//ビーンクラスのオブジェクト生成
		UserBean userBean = new UserBean();
		//主キー検索で取得した情報をビーンクラスにコピー
		BeanUtils.copyProperties(user, userBean);
		//ビーンクラスの情報をリクエストスコープに保存
		model.addAttribute("user", userBean);
		//出品者登録 入力画面に遷移
		return "seller/regist/regist_input";
	}
	
	/**
	 * 出品者登録 完了処理
	 * 
	 * @param id 会員id
	 * @param sellerForm 
	 * @param model
	 * @return 出品者申請完了画面に遷移
	 */
	@PostMapping("/seller/regist/complete")
	public String sellerRegistComplete(@Valid @ModelAttribute SellerForm sellerForm, BindingResult result, Model model) {
		String returnStr = "/seller/regist/regist_complete";
		
		if(result.hasErrors()) {
			session.setAttribute("result", result);
			//出品者申請入力画面へ遷移
			return "seller/regist/regist_input";
		}
		
		//パスワードチェック
		if(sellerForm.getRegistPassword().equals("qweQWE123")) {
			//フォームの入力値に「(出品者)」を追加
			String name = sellerForm.getName();
			sellerForm.setName(name + "(出品者)");
			
			//セッションスコープからログイン中のユーザIDを取得
			Integer id = ((UserBean) session.getAttribute("user")).getId();
			
			//取得したIDで主キー検索、該当するエンティティ情報を取得
			User user = userRepository.getReferenceById(id);
			
			//フォームの入力値をエンティティにコピー
			BeanUtils.copyProperties(sellerForm, user, "registPassword");
			
			//エンティティ情報を更新
			user=userRepository.save(user);
			
			//ビーンクラスをオブジェクト化し、エンティティをクラスにコピー
			UserBean userBean = new UserBean();
			BeanUtils.copyProperties(user, userBean);
			
			//ビーンクラス情報をリクエストスコープに保存
			model.addAttribute("user", userBean);
			
			//セッションのユーザ名に出品者用ユーザ名をセット
			UserBean sellerUserBean = (UserBean)session.getAttribute("user");
			sellerUserBean.setName(sellerForm.getName());
			
			//セッション情報を更新
			session.setAttribute("user", sellerUserBean);
			
			//申請完了画面に遷移
			//二重送信対策のためリダイレクトを行う
			returnStr = "redirect:/seller/regist/regist_complete";
			
		} else {
			//申請入力画面にリダイレクト
			returnStr = "redirect:/seller/user/regist";
		}
		
		return returnStr;
	}
	
	/**
	 * 出品者登録 完了処理
	 * 
	 * @return 出品者申請完了画面に遷移
	 */
	@GetMapping("/seller/regist/regist_complete")
	public String registCompleteFinish() {
		//申請完了画面に遷移
		return "seller/regist/regist_complete";
	}
	
}
