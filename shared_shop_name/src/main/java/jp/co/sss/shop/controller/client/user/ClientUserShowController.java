package jp.co.sss.shop.controller.client.user;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import jakarta.servlet.http.HttpSession;
import jp.co.sss.shop.bean.UserBean;
import jp.co.sss.shop.entity.User;
import jp.co.sss.shop.repository.UserRepository;


@Controller
public class ClientUserShowController {
	@Autowired
	UserRepository repository;
	
	@Autowired
	HttpSession session;
	
	/**
	 * 一般会員詳細表示
	 * 
	 * @author 福地
	 * @param userBean ユーザー情報
	 * @return
	 */
	@RequestMapping(path = "/client/user/detail", method = { RequestMethod.GET, RequestMethod.POST })
	public String showUserDetail(UserBean userBean) {
		
		UserBean sessionUser = (UserBean) session.getAttribute("user");
		
		User user = repository.findByEmail(sessionUser.getEmail());
		
		BeanUtils.copyProperties(user, userBean);
		
		return "client/user/detail";
	}
	
	
	

}
