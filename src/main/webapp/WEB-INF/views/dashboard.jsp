<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html><html lang="en"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1"><title>FR01 account portal</title><link rel="stylesheet" href="<c:url value='/app.css'/>"></head><body><main><p class="brand">Campus account portal</p>
<h1>Account dashboard</h1><p>Welcome, <c:out value="${displayName}"/>.</p>
<dl><dt>Active role</dt><dd><c:out value="${activeRole}"/></dd><dt>Requested role</dt><dd><c:out value="${requestedRole}"/></dd></dl>
<c:if test="${activeRole == 'SPONSOR'}"><p><a href="<c:url value='/dashboard/sponsor'/>">Sponsor area</a></p></c:if>
<c:if test="${activeRole == 'MAINTAINER'}"><p><a href="<c:url value='/dashboard/maintainer'/>">Maintainer area</a></p></c:if>
<form action="<c:url value='/auth'/>" method="post"><input type="hidden" name="action" value="logout"><input type="hidden" name="csrf" value="<c:out value='${csrf}'/>"><button>Sign out</button></form></main></body></html>