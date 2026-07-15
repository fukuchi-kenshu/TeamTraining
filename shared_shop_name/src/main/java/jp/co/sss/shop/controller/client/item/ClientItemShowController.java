package jp.co.sss.shop.controller.client.item;

import java.util.List;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import jp.co.sss.shop.bean.ItemBean;
import jp.co.sss.shop.entity.Category;
import jp.co.sss.shop.entity.Item;
import jp.co.sss.shop.repository.ItemRepository;
import jp.co.sss.shop.repository.OrderItemRepository;
import jp.co.sss.shop.service.BeanTools;

/**
 * 商品管理 一覧表示機能(一般会員用)のコントローラクラス
 *
 * @author SystemShared
 */
@Controller
public class ClientItemShowController {
	/**
	 * 商品情報
	 */
	@Autowired
	ItemRepository itemRepository;
	
	@Autowired
	OrderItemRepository orderItemRepository;
	
	/**
	 * Entity、Form、Bean間のデータコピーサービス
	 */
	@Autowired
	BeanTools beanTools;

	/**
	 * トップ画面 表示処理
	 *
	 * @param model    Viewとの値受渡し
	 * @return "index" トップ画面
	 */
	@RequestMapping(path = "/", method = { RequestMethod.GET, RequestMethod.POST })
	public String index(Model model, Pageable pageable) {
	    
	    Pageable customPageable = PageRequest.of(pageable.getPageNumber(), 10);
	    
	    List<Item> salesItem = orderItemRepository.findItemsOrderBySalesDesc();
	    Page<Item> itemsPage;
	    List<Item> itemList;
	    Integer sortType = null;
	    
	    if (salesItem.isEmpty()) {
	        itemsPage = itemRepository.findByDeleteFlagOrderByInsertDateDescPage(0, customPageable);
	        itemList = itemsPage.getContent();
	    } else {
	        itemsPage = orderItemRepository.findItemsOrderBySalesDesc2(customPageable);
	        itemList = itemsPage.getContent();
	        sortType = 1;
	    }
	    
	    model.addAttribute("pages", itemsPage);
	    model.addAttribute("items", itemList);
	    model.addAttribute("sortType", sortType);
	    
	    model.addAttribute("url", "/");
	    
	    return "index";
	}

	/**67行まで
	 * 一覧表示用処理---------------------------------------
	 * @author 宮里
	 * @param model　Viewとの値受け渡し
	 * @return 商品一覧表示画面
	 */

	@GetMapping("/client/item/list/{sortType}")
	public String showItemList(@PathVariable Integer sortType, Integer categoryId, Model model,Pageable pageable) {
		
		if (categoryId == null) {//カテゴリIDなし（カテゴリ検索しない）
			if (sortType == 1) {//新着順
				model.addAttribute("items", itemRepository.findByDeleteFlagOrderByInsertDateDesc(0));
			} else {//売れ筋順
				model.addAttribute("items", orderItemRepository.findItemsOrderBySalesDesc());
			}
		} else if (categoryId != null) { //カテゴリIDあり(カテゴリ検索)
			model.addAttribute("items", itemRepository.findByCategoryIdAndDeleteFlag(categoryId, 0));
			Category cat = new Category();
			cat.setId(categoryId);
			if (sortType == 1) {//新着順
				model.addAttribute("items", itemRepository.findByCategoryIdAndDeleteFlagOrderByInsertDateDesc(categoryId,0));
			} else {//売れ筋順
				model.addAttribute("items", orderItemRepository.findItemsOrderBySalesDescAndCategory(cat,0));
			}
			model.addAttribute("categoryId", categoryId);
		}
		model.addAttribute("sortType", sortType);
		return "client/item/list";
	}

	

	/**
	 * -----------------------------------------------------
	 */
	/**
	 * 商品詳細画面
	 * @author 安里
	 * @param model　Viewとの値受け渡し
	 * @return 商品詳細画面
	 * -----------------------------------------
	 */

	@GetMapping("/client/item/detail/{id}")
	public String itemDetail(@PathVariable Integer id, Model model) {
		Item item = itemRepository.getReferenceById(id);
		if (item == null) {
			return "redirect:/error";
		}
		ItemBean itemBean = new ItemBean();
		BeanUtils.copyProperties(item, itemBean);
		itemBean.setCategoryName(item.getCategory().getName());
		model.addAttribute("item", itemBean);
		return "client/item/detail";
	}

	/**
	 * -----------------------------------------------------
	 */
}
