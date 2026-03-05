<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c"   uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"  %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <title>Lookbook – Fashop</title>
  <link rel="stylesheet" href="<c:url value='/assets/css/styles.css'/>">
  <!-- phần style riêng cho lookbook, rất mỏng – còn lại tận dụng styles.css -->
  <style>
    .lb-hero img { width:100%; height:68vh; object-fit:cover; border-radius:16px; filter:brightness(0.72); }
    .lb-hero .overlay {
      position:absolute; inset:0; display:flex; align-items:center; justify-content:center; text-align:center; color:#fff;
      padding:0 2rem;
    }
    .lb-hero h1 { font-size: clamp(32px, 6vw, 64px); line-height:1.05; margin:0 0 .5rem; font-weight:800; }
    .lb-hero p.lead { opacity:.9; font-size:clamp(14px, 2.2vw, 18px); margin:0; }
    .lb-intro { max-width:900px; margin:48px auto 12px; padding:0 16px; line-height:1.9; font-size:18px; color:var(--text, #e7e7e7); }
    .lb-intro.light { color:#333; }
    .lb-gallery { display:grid; gap:16px; grid-template-columns: repeat(auto-fit, minmax(240px, 1fr)); margin:28px auto 56px; padding:0 16px; max-width:1100px; }
    .lb-gallery .card { overflow:hidden; border-radius:14px; background:rgba(255,255,255,.04); box-shadow: 0 1px 8px rgba(0,0,0,.08); }
    .lb-gallery img { width:100%; height:320px; object-fit:cover; display:block; transition:transform .35s ease; }
    .lb-gallery .card:hover img { transform: scale(1.03);}
    .lb-quote { max-width:900px; margin:12px auto 48px; padding:0 16px; text-align:center; font-style:italic; opacity:.85; }
    /* nếu theme bạn sáng, body đã trắng sẵn – giữ nguyên; nếu theme tối, đoạn intro đã dùng màu chữ var(--text) */
  </style>
</head>
<body>
<fmt:setLocale value="vi_VN"/>

<%@ include file="_layout/header.jspf" %>

<section class="hero lb-hero" style="position:relative;">
  <img src="<c:url value='/assets/img/lookbook/lookbook-banner.jpg'/>" alt="Lookbook banner">
  <div class="overlay">
    <div>
      <h1>Tin tưởng tạo nên khác biệt.</h1>
      <p class="lead">Exceptional quality · Ethical factories · Radical Transparency</p>
    </div>
  </div>
</section>

<section class="lb-intro <c:out value='${requestScope.theme == "light" ? "light" : ""}'/>">
  <p>
    Tại <strong>Fashop</strong>, chúng tôi tin rằng lựa chọn đúng đắn cũng nên dễ dàng như khoác lên mình một chiếc áo vừa vặn.
    Vì thế, chúng tôi hợp tác với những nhà máy có đạo đức, chỉ chọn vật liệu tinh tuyển và chia sẻ minh bạch câu chuyện
    đằng sau từng sản phẩm – kể cả chi phí thực.
  </p>
  <p>
    Đó là cách làm mới. Chúng tôi gọi đó là <em>Minh bạch triệt để</em>.
  </p>
</section>

<section class="lb-gallery container">
  <div class="card"><img src="<c:url value='/assets/img/lookbook/look1.jpg'/>"  alt="Look 1"></div>
  <div class="card"><img src="<c:url value='/assets/img/lookbook/look2.jpg'/>"  alt="Look 2"></div>
  <div class="card"><img src="<c:url value='/assets/img/lookbook/look3.jpg'/>"  alt="Look 3"></div>
  <div class="card"><img src="<c:url value='/assets/img/lookbook/look4.jpg'/>"  alt="Look 4"></div>
  <div class="card"><img src="<c:url value='/assets/img/lookbook/look5.jpg'/>"  alt="Look 5"></div>
  <div class="card"><img src="<c:url value='/assets/img/lookbook/look6.jpg'/>"  alt="Look 6"></div>
</section>

<p class="lb-quote">“Đẹp, tối giản và bền vững – đó là tinh thần của mỗi bộ sưu tập Fashop.”</p>

<%@ include file="_layout/footer.jspf" %>

</body>
</html>
