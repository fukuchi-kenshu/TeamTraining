package jp.co.sss.shop.controller.client.order;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jp.co.sss.shop.bean.BasketBean;
import jp.co.sss.shop.bean.OrderItemBean;
import jp.co.sss.shop.bean.UserBean;
import jp.co.sss.shop.entity.Item;
import jp.co.sss.shop.entity.Order;
import jp.co.sss.shop.entity.OrderItem;
import jp.co.sss.shop.entity.User;
import jp.co.sss.shop.form.OrderForm;
import jp.co.sss.shop.repository.ItemRepository;
import jp.co.sss.shop.repository.OrderItemRepository;
import jp.co.sss.shop.repository.OrderRepository;
import jp.co.sss.shop.repository.UserRepository;

@Controller
public class ClientOrderRegistController {

    @Autowired
    OrderRepository orderRepository;
    
    @Autowired
    OrderItemRepository orderitemRepository;
    
    @Autowired
    ItemRepository itemRepository;
    
    @Autowired
    UserRepository userRepository;

    @Autowired
    HttpSession session;
    
//	@Autowired
//	PriceCalc priceCalc;
//	
//    //商品のリストを表す配列
//    private ArrayList<BasketBean> BasketList = new ArrayList<>();
//    //カート内の合計金額
//    private int subtotal;
	
//	public class Cart {
//	    //商品のリストを表す配列
//	    private ArrayList<BasketBean> BasketList = new ArrayList<>();
//	    //カート内の合計金額
//	    private int subtotal;
////
//	    public void setBasketList(ArrayList<BasketBean> prodactsList) {
//	        this.BasketList = prodactsList;
//	    }
//
//	    public ArrayList<BasketBean> getProdactsList() {
//	        return this.BasketList;
//	    }
//	    //カート内の合計金額を求める関数
//	    public void setsubtota(Cart cart) {
//	        this.subtotal = 0;
//	        for(int i = 0; i < cart.BasketList.size(); i++){
//	            this.subtotal += cart.BasketList.get(i).getPrice() * cart.BasketList.get(i).getOrderNum();
//	        }
//	    }
//
//	    public int getSumPrice() {
//	        return this.subtotal;
//	    }
//
//	    //カートの中身を表示するメソッド
//	    public void printCart(Cart cart){
//	        for(int i = 0; i < cart.BasketList.size(); i++){
//	            System.out.println("商品名 : " + cart.BasketList.get(i).getName() + " 数量 : " + cart.BasketList.get(i).getOrderNum() + "　在庫数 : " + cart.BasketList.get(i).getStock());
//	        }
//	    }


  
    @RequestMapping(path = "/client/order/address/input", method = RequestMethod.POST)
    public String inputRegist(@ModelAttribute OrderForm orderForm, HttpSession session, Model model) {
    	
    	List<BasketBean> basketBeans = (List <BasketBean>)session.getAttribute("basketBeans");
		
    	if(!(basketBeans == null)) {
			//かごから商品を一つずつ取り出す
			for(int i = 0; i < basketBeans.size(); i++) {
				BasketBean bean = basketBeans.get(i);
				Item item = itemRepository.getReferenceById(bean.getId());
				//itemの在庫情報と注文しようとしている注文数を比較
				//注文数の方が多ければアイテムの在庫数に変更し、エラー文を表示
				if(bean.getOrderNum() > item.getStock()) {
					
					return "redirect:/client/basket/list";
				}
			}
    	}
    	
        return "client/order/address_input";
    }
    
    @RequestMapping(path = "/client/order/payment/input", method = RequestMethod.POST)
    public String inputpayment(@ModelAttribute OrderForm orderForm ,Model model) {
    	if (orderForm.getPayMethod() == null) {
            orderForm.setPayMethod(1); 
        }
    	model.addAttribute("orderForm", orderForm);
    

        return "client/order/payment_input";
    }

  
    @RequestMapping(path = "/client/order/check", method = RequestMethod.POST)
    public String checkRegist(@Valid @ModelAttribute OrderForm orderForm, BindingResult result,Model model) {

        if (result.hasErrors()) {
            return "client/order/address_input";
        }
        
        if (session.getAttribute("basketBeans") == null) {
            return "redirect:/client/basket/list";
        }
        
        Integer total = 0;
        
        List<BasketBean> basketBeans = (List<BasketBean>)session.getAttribute("basketBeans");
        List<OrderItemBean> orderItemBeans = new ArrayList<>();
        
        for(BasketBean bean : basketBeans) {
        	OrderItemBean orderItemBean = new OrderItemBean();
        	BeanUtils.copyProperties(bean, orderItemBean);
        	orderItemBean.setSubtotal(orderItemBean.getPrice()*orderItemBean.getOrderNum());
        	
        	total += orderItemBean.getSubtotal();
        	orderItemBeans.add(orderItemBean);
        	
        }
        
       

//        BasketBean bas = (BasketBean) session.getAttribute("basketBeans");
//        
//        System.out.println(bas.getName());
//        
//        System.out.println(orderItemBean.getName());
        
        model.addAttribute("orderForm", orderForm);
        model.addAttribute("total", total);
        model.addAttribute("orderItemBean", orderItemBeans);
        session.setAttribute("orderItemBeans", orderItemBeans);
        session.setAttribute("orderForm", orderForm);
//        BeanUtils.copyProperties(session.getAttribute("basketBeans"),orderItemBean);
        
//        System.out.println("ID："+orderItemBean.getId());
//        System.out.println("Name："+orderItemBean.getName());
//        System.out.println("Price："+orderItemBean.getPrice()); //null
//        System.out.println("Class："+orderItemBean.getClass());
//        System.out.println("OrderNum："+orderItemBean.getOrderNum());
//        System.out.println("Subtotal："+orderItemBean.getSubtotal()); //null
//        System.out.println("Image："+orderItemBean.getImage());
//	
        
       
        

//        model.addAttribute("total",orderItemBean.getSubtotal());

        return "client/order/check";
    }


//    @RequestMapping(path = "/client/order/complete", method = RequestMethod.POST)
//    public String completeRegist(@ModelAttribute OrderForm form, Model model) {
//
//        Order order = new Order();
//        OrderItem orderitem = new OrderItem();
//
//        order.setPostalCode(form.getPostalCode());
//        order.setAddress(form.getAddress());
//        order.setName(form.getName());
//        order.setPhoneNumber(form.getPhoneNumber());
//        order.setPayMethod(form.getPayMethod());
//        
//        
//        User user = (User) session.getAttribute("user");
//
//        if (user != null) {
//            order.setUser(user);
//        }
//
//        orderRepository.save(order);
//        orderitemRepository.save(orderitem);
//        
//
//        model.addAttribute("order", order);
//
//        return "client/order/complete";
//    }
//
////    
//    @RequestMapping(path = "/client/order/complete", method = RequestMethod.POST)
//    public String completeRegist(OrderForm orderForm, Model model,OrderItemBean orderItemBean ) {
////    	 Order order = new Order();
////         OrderItem orderitem = new OrderItem();
////         orderRepository.save(order);
////         orderitemRepository.save(orderitem);
////         BeanUtils.copyProperties(session.getAttribute("basketBeans"),orderItemBean);
//    	 model.addAttribute("orderForm", orderForm);
//    	 model.addAttribute("orderItemBean", session.getAttribute("basketBeans"));
//    	 model.addAttribute("total",orderItemBean.getSubtotal());
//    	
//     
//
//        return  "/client/order/complete";
//    }
//    
//    
//    
//    @RequestMapping(path = "/client/order/complete", method = RequestMethod.POST)
//    public String completeRegist(@ModelAttribute OrderForm orderForm,Model model) {
//    	
//        List<OrderItemBean> orderItemBeans = (List<OrderItemBean>)model.getAttribute("orderItemBean");
//        
//        for(OrderItemBean bean : orderItemBeans) {
//        	OrderItem orderItem = new OrderItem();
//        	orderItem.setQuantity(bean.getOrderNum());
//        	orderItem.setOrder((Order)model.getAttribute("orderForm"));
//        	
//        	Item item = new Item();
//        	item = itemRepository.getReferenceById(bean.getId());
//        	orderItem.setItem(item);
//        	
//        	orderItem.setPrice(bean.getPrice());
//        	orderitemRepository.save(orderItem);
//        	
//        }
//        
//        Order order = new Order();
//    	
//        BeanUtils.copyProperties(model.getAttribute("orderForm"), order, "id");
//        
//        orderRepository.save(order);
//        
//        Date date = new Date();
//        
//        return "client/order/complete";
//    }
//        
//        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
//        
//        order.setInsertDate(date);
        
        
//        --------------------
        
    @RequestMapping(path = "/client/order/complete", method = RequestMethod.POST)
    public String completeRegist(Model model) {

        List<OrderItemBean> orderItemBeans =
                (List<OrderItemBean>) session.getAttribute("orderItemBeans");

        OrderForm orderForm =
                (OrderForm) session.getAttribute("orderForm");

        if (orderItemBeans == null || orderForm == null) {
            return "redirect:/client/basket/list";
        }

        // ログインユーザー取得
        UserBean userBean = (UserBean) session.getAttribute("user");

        if (userBean == null) {
            return "redirect:/login";
        }

        User user = userRepository.getReferenceById(userBean.getId());

        // 注文保存
        Order order = new Order();
        BeanUtils.copyProperties(orderForm, order, "id");

        // user_id を設定
        order.setUser(user);

        orderRepository.save(order);

        // 注文明細保存
        for (OrderItemBean bean : orderItemBeans) {

            OrderItem orderItem = new OrderItem();

            orderItem.setQuantity(bean.getOrderNum());

            Item item = itemRepository.getReferenceById(bean.getId());
            orderItem.setItem(item);

            orderItem.setPrice(bean.getPrice());

            // 保存した注文と紐付け
            orderItem.setOrder(order);

            orderitemRepository.save(orderItem);
            
           item.setStock(item.getStock()-orderItem.getQuantity());
           
           itemRepository.save(item);
           
        }

        // セッション情報削除
        session.removeAttribute("basketBeans");
        session.removeAttribute("orderItemBeans");
        session.removeAttribute("orderForm");

        return "client/order/complete";
    }
        
//        ----------------------------------
    
//    Modelは画面間で使えないのでSessionに変更した
//    注文データをセッションで保持するようにした
//    Orderにログインユーザーをセットしていなかったので追加した
//    その結果エラーが解消された
        


   

//        // 注文保存
//        orderRepository.save(order);
//
//        // セッションの買い物かご取得
//        OrderItemBean basket = new OrderItemBean();

//        BeanUtils.copyProperties(
//                session.getAttribute("basketBeans"),
//                basket);
//
//        // 商品取得
//        Item item =
//                itemRepository.getReferenceById(
//                        basket.getId());
//
//        // 注文商品作成
//        OrderItem orderItem = new OrderItem();
//
//        orderItem.setOrder(order);
//        orderItem.setItem(item);
//        orderItem.setQuantity(
//                basket.getOrderNum());
//        orderItem.setPrice(
//                basket.getPrice());
//
//        // 注文商品保存
//        orderitemRepository.save(orderItem);
//
        // 注文後に買い物かご削除
//        session.removeAttribute("basketBeans");
//
//        model.addAttribute("order", order);
//
        
    


    

    @RequestMapping(path = "/client/order/back", method = RequestMethod.POST)
    public String backInputRegist(
            @ModelAttribute OrderForm orderForm) {

        return "client/order/address/input";
    }
}

