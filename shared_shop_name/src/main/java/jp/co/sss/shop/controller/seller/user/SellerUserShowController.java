package jp.co.sss.shop.controller.seller.user;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpSession;
import jp.co.sss.shop.bean.UserBean;
import jp.co.sss.shop.entity.User;
import jp.co.sss.shop.repository.UserRepository;

/**
 * 出品者管理 出品者詳細画面表示機能(出品者)のコントローラクラス
 *
 * @author 福地
 */
@Controller
public class SellerUserShowController {
	
	@Autowired
	UserRepository repository;
	
	@Autowired
	HttpSession session;

	@GetMapping("/seller/user/detail")
	public String showSellerUserDetail(UserBean userBean, Model model) {
		UserBean sessionUser = (UserBean) session.getAttribute("user");
		
		User user = repository.findByEmail(sessionUser.getEmail());
		
		BeanUtils.copyProperties(user, userBean);
		
		return "client/user/seller_detail";
	}

}
