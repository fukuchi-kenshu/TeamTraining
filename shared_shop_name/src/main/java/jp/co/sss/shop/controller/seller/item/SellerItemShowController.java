package jp.co.sss.shop.controller.seller.item;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import jakarta.servlet.http.HttpSession;
import jp.co.sss.shop.bean.ItemBean;
import jp.co.sss.shop.bean.UserBean;
import jp.co.sss.shop.entity.Item;
import jp.co.sss.shop.repository.ItemRepository;
import jp.co.sss.shop.repository.SellerItemRepository;
import jp.co.sss.shop.service.BeanTools;
import jp.co.sss.shop.util.Constant;

/**
 * 商品管理 商品一覧表示(出品者)のコントローラクラス
 *
 * @author 宮里
 */
@Controller
public class SellerItemShowController {
	/**
	 * 商品情報
	 */
	@Autowired
	ItemRepository itemRepository;

	/**
	 * 出品者の商品情報
	 */
	@Autowired
	SellerItemRepository sellerItemRepository;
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
	 * 一覧データ取得、一覧表示　処理
	 *
	 * @param model Viewとの値受渡し
	 * @param pageable ページ制御用
	 * @return "seller/category/list" 一覧画面 表示
	 */
	@RequestMapping(path = "/seller/item/list", method = { RequestMethod.GET, RequestMethod.POST })
	public String showItemList(Model model, Pageable pageable) {
		
		//セッションスコープからログイン中のユーザ名を取得
		Integer Id = ((UserBean)session.getAttribute("user")).getId();
		
		//説明文に含まれる出品者名で検索
		Integer userId = Id;
		
		//出品者が出品した商品だけ取得
		List<Item> sellerItemList = sellerItemRepository.findByDeleteFlagAndDescriptionContainingOrderByIdDesc(0,userId);
		
		//商品情報をviewへ渡す
		model.addAttribute("items",sellerItemList);
	
		//商品登録・変更・削除用のセッションスコープを初期化
		session.removeAttribute("itemForm");

		return "seller/item/list";
	}
	
	/**
	 * 商品情報詳細表示処理
	 *
	 * @param id  商品ID
	 * @param model  Viewとの値受渡し
	 * @return "seller/item/detail" 詳細画面 表示
	 * 
	 * TIPS: 一般会員向けの商品詳細表示機能に類似した処理です。
	 */
	@RequestMapping(path = "/seller/item/detail/{id}", method = { RequestMethod.GET, RequestMethod.POST })
	public String showItem(@PathVariable int id, Model model) {

		// 対象の商品情報を取得
		Item item = itemRepository.findByIdAndDeleteFlag(id, Constant.NOT_DELETED);

		if (item == null) {
			// 対象が無い場合、エラー
			return "redirect:/syserror";
		}

		//Itemエンティティの各フィールドの値をItemBeanにコピー
		ItemBean itemBean = beanTools.copyEntityToItemBean(item);

		// 商品情報をViewへ渡す
		model.addAttribute("item", itemBean);
		//商品登録・変更・削除用のセッションスコープを初期化
		session.removeAttribute("itemForm");

		return "seller/item/detail";
	}

}
