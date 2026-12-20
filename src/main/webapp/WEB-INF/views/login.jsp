<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html><html lang="en"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1"><title>FR01 account portal</title><link rel="stylesheet" href="<c:url value='/app.css'/>"></head><body><main><p class="brand">Campus account portal</p>
<h1>Sign in</h1><c:if test="${not empty notice}"><p role="status" class="notice"><c:out value="${notice}"/></p></c:if>
<form method="post" action="<c:url value='/auth'/>">
<input type="hidden" name="action" value="login"><input type="hidden" name="csrf" value="<c:out value='${csrf}'/>">
<label for="email">Email address</label><input id="email" name="email" type="email" maxlength="254" autocomplete="username" required>
<label for="password">Password</label><input id="password" name="password" type="password" maxlength="128" autocomplete="current-password" required>
<button>Sign in</button></form>
<p>New here? <a href="<c:url value='/auth?action=register'/>">Create an account</a></p></main></body></html>