<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html><html lang="en"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1"><title>FR01 account portal</title><link rel="stylesheet" href="<c:url value='/app.css'/>"></head><body><main><p class="brand">Campus account portal</p>
<h1>Create an account</h1><c:if test="${not empty notice}"><p role="status" class="notice"><c:out value="${notice}"/></p></c:if>
<form method="post" action="<c:url value='/auth'/>">
<input type="hidden" name="action" value="register"><input type="hidden" name="csrf" value="<c:out value='${csrf}'/>">
<label for="name">Name</label><input id="name" name="name" maxlength="100" autocomplete="name" required>
<label for="email">Email address</label><input id="email" name="email" type="email" maxlength="254" autocomplete="email" required>
<label for="password">Password (at least 15 characters)</label><input id="password" name="password" type="password" minlength="15" maxlength="128" autocomplete="new-password" required>
<label for="confirm">Confirm password</label><input id="confirm" name="confirmPassword" type="password" minlength="15" maxlength="128" autocomplete="new-password" required>
<label for="role">Requested account type</label><select id="role" name="requestedRole"><option>USER</option><option>SPONSOR</option><option>MAINTAINER</option></select>
<p class="hint">New accounts start as USER. Other roles require approval.</p><button>Create account</button></form>
<p><a href="<c:url value='/auth'/>">Return to sign in</a></p></main></body></html>