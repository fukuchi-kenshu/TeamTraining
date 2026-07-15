package jp.co.sss.shop.controller.client.basket;

import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jp.co.sss.shop.bean.BasketBean;
import jp.co.sss.shop.bean.ItemBean;
import jp.co.sss.shop.entity.Item;
import jp.co.sss.shop.repository.ItemRepository;


@Controller
public class BasketShowList {
	
	@Autowired
	HttpSession session;
	
	@Autowired
	ItemRepository itemRepository;
	
	/**
	 * 買い物かごの情報を取得し表示
	 * 
	 * @author Sasaki
	 * 
	 * @return 買い物かごへ遷移
	 */
	@GetMapping(path = "/client/basket/list")
	public String clientBasketList(HttpSession session, Model model) {
		
		//他のユーザが注文したのちに再度かごを表示したときの処理
		List<BasketBean> basketBeans = (List <BasketBean>)session.getAttribute("basketBeans");
		
		//redirect用変数
		boolean willBack = false;
		
		if(!(basketBeans == null)){
			//かごから商品を一つずつ取り出す
			for(int i = 0; i < basketBeans.size(); i++) {
				BasketBean bean = basketBeans.get(i);
				Item item = itemRepository.getReferenceById(bean.getId());
				//itemの在庫情報と注文しようとしている注文数を比較
				//注文数の方が多ければアイテムの在庫数に変更し、エラー文を表示
				if(bean.getOrderNum() > item.getStock()) {
					model.addAttribute("itemNameListLessThan", bean.getName());
					if(item.getStock() == 0) {
						basketBeans.remove(i);
					} else {
						bean.setOrderNum(item.getStock());
						basketBeans.set(i, bean);
					}
					willBack = true;
					
				}
			}
		}
			
		if(willBack) {
			session.setAttribute("basketBeans", basketBeans);
			if(basketBeans.size() == 0) {
				session.removeAttribute("basketBeans");
			}
			return "redirect:/client/basket/list";
		}
		
		return "client/basket/list";
	}
	
	
	/**
	 * 買い物かごへ商品を追加し、買い物かごを表示
	 * 
	 * 
	 * @author Sasaki
	 * @param itemBean modelからアイテムを取得
	 * @param model リクエストスコープ
	 * 
	 * @return 買い物かごリストへ遷移
	 */
	@PostMapping(path = "/client/basket/add")
	public String clientBasketAdd(ItemBean itemBean, Model model) {
		
		//sessionにすでに買い物かごが存在しているか確認
		List<BasketBean> basketBeans = (List <BasketBean>)session.getAttribute("basketBeans");
		
		//sessionに買い物かごがない場合新しくリストを作成
		if(basketBeans == null) {
			basketBeans = new ArrayList<>();
		}
		
		//商品詳細でクリックされた商品の情報をビーンにコピー//
		Item item = itemRepository.getReferenceById(itemBean.getId());
		BasketBean basketBean = new BasketBean();
		BeanUtils.copyProperties(item, basketBean);
		//--------------------------------------------------//
		
		//選んだ商品が在庫切れの際
		if(basketBean.getStock() <= 0) {
			//在庫がない商品の名前をmodelに保存
			model.addAttribute("itemNameListZero", basketBean.getName());
			
			return "redirect/:client/basket/list";
		}
		
		//注文数追加判定
		boolean isEnd = false;
		
		for(BasketBean bean : basketBeans) {
			//取り出したbeanと追加しようとしているbeanのIdが同じか判定
			if(bean.getId().equals(basketBean.getId())) {
				//在庫が注文数より多ければ注文数を増やし、逆ならリダイレクトする
				if(bean.getStock() > bean.getOrderNum()) {
					bean.setOrderNum(1 + bean.getOrderNum());
					isEnd = true;
				} else {
					//在庫以上の注文をしようとしている商品の名前をmodelに保存
					model.addAttribute("itemNameListLessThan", basketBean.getName());
					
					return "redirect:/client/basket/list";
				}
			}
		}
		
		//basketBeanをすべて取り出しても該当商品がなかった時の処理
		if(!(isEnd)){
			//List basketBeansに商品を追加
			basketBeans.add(basketBean);
		}
		
		//sessionにList basketBeanを追加
		session.setAttribute("basketBeans", basketBeans);
		
//		return "redirect:/client/basket/list";
		return "redirect:/client/item/list/1";
	}
	
	/**
	 * 買い物かごから一つの商品の数を減らす/削除する
	 * 
	 * @author Sasaki
	 * @param id 削除ボタンが押されたitemのid
	 * @param session セッションスコープ
	 * 
	 * @return 買い物かごリストへ遷移
	 */
	@PostMapping(path = "client/basket/delete")
	public String clientBasketDelete(@RequestParam("id") Integer id, HttpSession session) {
		
		//sessionからリストを取得
		List<BasketBean> basketBeans = (List<BasketBean>) session.getAttribute("basketBeans");
		
		//リストの長さだけ繰り返し、削除するアイテムを探す
		//拡張for文ではremoveを行うとexceptionを吐くので注意
		for(int i = 0; i < basketBeans.size(); i++) {
			//リストのオブジェクトを取得
			BasketBean bean = basketBeans.get(i);
			//ビューで選ばれたアイテムIdで一緒であれば処理を行う
			if(bean.getId() == id) {
				//注文数が2以上なら一つ減らし、2未満であればオブジェクトを削除
				if(bean.getOrderNum() >= 2) {
					bean.setOrderNum(bean.getOrderNum() - 1);
				} else {
					basketBeans.remove(i);
				}
			}
		}
		
		//リストの中身がなければsessionからリストを削除
		if(basketBeans.size() == 0) {
			session.removeAttribute("basketBeans");
		} else { //でなければそのままsessionに保存
			session.setAttribute("basketBeans", basketBeans);
		}
		
		return "redirect:/client/basket/list";
	}
	
	/**
	 * 買い物かごから全ての商品を削除する
	 * 
	 * @author Sasaki
	 * @param session セッションスコープ
	 * 
	 * @return
	 */
	@PostMapping(path = "/client/basket/allDelete")
	public String clientBasketAllDelete(HttpSession session) {
		
		session.removeAttribute("basketBeans");
		
		return "redirect:/client/basket/list";
	}
}
