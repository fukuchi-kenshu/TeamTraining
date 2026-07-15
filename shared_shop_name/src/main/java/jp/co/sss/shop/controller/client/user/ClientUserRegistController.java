package jp.co.sss.shop.controller.client.user;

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

@Controller
public class ClientUserRegistController {

	@Autowired
	UserRepository repository;

	@Autowired
	HttpSession session;

	/**
	 *  @author 福地
	 * (新規登録リンク クリック時処理)
	 */
	@GetMapping("/client/user/regist/input/init")
	public String createUserInput() {
		// 入力フォーム情報を新規生成
		UserForm newForm = new UserForm();
		session.setAttribute("newForm", newForm);

		return "redirect:/client/user/regist/input";
	}

	/**
	 *  @author 福地
	 * (新規登録ボタン 押下時処理)、(確認画面-戻るボタン 押下時処理)
	 */
	@PostMapping("/client/user/regist/input")
	public String check(UserForm form) {
		UserForm sessionForm = (UserForm) session.getAttribute("newForm");

		if (sessionForm == null) {
			sessionForm = new UserForm();
			// 必要な情報をセット
			sessionForm.setAuthority(2);
		}

		sessionForm.setEmail(form.getEmail());
		sessionForm.setPassword(form.getPassword());
		sessionForm.setName(form.getName());
		sessionForm.setPostalCode(form.getPostalCode());
		sessionForm.setAddress(form.getAddress());
		sessionForm.setPhoneNumber(form.getPhoneNumber());

		session.setAttribute("newForm", sessionForm);

		return "redirect:/client/user/regist/input";
	}

	/**
	 * (登録画面表示処理)
	 */
	@GetMapping("/client/user/regist/input")
	public String showCreateUser(Model model) {
		
		UserForm formData = (UserForm) session.getAttribute("newForm");

		BindingResult result = (BindingResult) session.getAttribute("err");
		
		if (result != null) {
			model.addAttribute("org.springframework.validation.BindingResult.userForm", result);
			session.removeAttribute("err");
		}
		
		model.addAttribute("userForm", formData);
		
		return "client/user/regist_input";
	}

	/**
	 * @author 福地
	 * (確認ボタン 押下時処理)
	 */
	@PostMapping("/client/user/regist/check")
	public String createPostCheck(@Valid@ModelAttribute UserForm form, BindingResult result) {
		
		UserForm sessionForm = (UserForm) session.getAttribute("newForm");
		if (sessionForm == null) {
			return "redirect:/syserror";
		}
		
		if (form.getAuthority() == null) {
			form.setAuthority(sessionForm.getAuthority());
		}
		
		session.setAttribute("newForm", form);
		
		if (result.hasErrors()) {
			session.setAttribute("err", result);
			return "redirect:/client/user/regist/input";
		}
		
		return "redirect:/client/user/regist/check";
	}

	/**
	 * @author 福地
	 * (登録確認画面表示処理)
	 */
	@GetMapping("/client/user/regist/check")
	public String createCheckView(Model model) {
		UserForm formData = (UserForm) session.getAttribute("newForm");

		model.addAttribute("userForm", formData);

		return "client/user/regist_check";
	}

	/**
	 * (登録ボタン 押下時処理)
	 */
	@PostMapping("/client/user/regist/complete")
	public String createComplete() {
		
		UserForm userForm = (UserForm) session.getAttribute("newForm");
		if (userForm == null) {
			return "redirect:/syserror";
		}

		User user = new User();
		BeanUtils.copyProperties(userForm, user);
		
		repository.save(user);
		
		UserBean userBean = new UserBean();
		BeanUtils.copyProperties(user, userBean);

		session.setAttribute("user", userBean);
		
		session.removeAttribute("newForm");

		return "redirect:/client/user/regist/complete";
	}

	/**
	 * @author 福地
	 * (登録完了画面表示処理)
	 */
	@GetMapping("/client/user/regist/complete")
	public String createCompleteView() {
		return "client/user/regist_complete";
	}
}
