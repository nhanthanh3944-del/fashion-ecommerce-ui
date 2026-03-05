<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Đăng nhập / Đăng ký</title>
  <link rel="stylesheet" href="<c:url value='/assets/css/styles.css'/>">
</head>
<body>
 <%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

<%@ include file="_layout/header.jspf" %>

<c:set var="tab"
       value="${empty param.tab ? (empty requestScope.tab ? 'login' : requestScope.tab) : param.tab}" />

<section class="container" style="max-width:880px; padding:32px 0;">
  <!-- Tabs -->
  <div class="auth-tabs">
    <a class="tab ${tab eq 'login' ? 'active' : ''}"
       href="${pageContext.request.contextPath}/auth?tab=login">Đăng nhập</a>
    <a class="tab ${tab eq 'register' ? 'active' : ''}"
       href="${pageContext.request.contextPath}/auth?tab=register">Đăng ký</a>
  </div>

  <c:if test="${not empty error}">
    <div class="alert">${error}</div>
  </c:if>

  <!-- Chỉ render 1 form -->
  <c:choose>
    <c:when test="${tab eq 'register'}">
      <!-- REGISTER -->
      <form class="card" method="post" action="${pageContext.request.contextPath}/register">
        <h2>Đăng ký</h2>
        <label>Họ và tên</label>
        <input type="text" name="name" required />

        <label>Email</label>
        <input type="email" name="email" required />

        <label>Mật khẩu</label>
        <input type="password" name="password" required minlength="6" />

        <label>Nhập lại mật khẩu</label>
        <input type="password" name="repassword" required minlength="6" />

        <input type="hidden" name="next" value="${param.next}" />
        <button class="btn primary" type="submit">Tạo tài khoản</button>
      </form>
    </c:when>

    <c:otherwise>
      <!-- LOGIN -->
      <form class="card" method="post" action="${pageContext.request.contextPath}/login">
        <h2>Đăng nhập</h2>
        <label>Email</label>
        <input type="email" name="email" required />

        <label>Mật khẩu</label>
        <input type="password" name="password" required minlength="6" />

        <input type="hidden" name="next" value="${param.next}" />
        <button class="btn primary" type="submit">Đăng nhập</button>
      </form>
    </c:otherwise>
  </c:choose>
</section>

<%@ include file="_layout/footer.jspf" %>

</body>
</html>
