<%-- Quản lý đánh giá (F10 – Nguyễn Ngọc Tường Vy). STAFF xem, tìm, lọc; chỉ ADMIN ẩn / hiện (servlet vẫn kiểm quyền). --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/admin/_head.jspf" %>
    <link href="${ctx}/assets/css/review.css" rel="stylesheet">
    <title><fmt:message key="reviews.admin.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/admin/_icons.jspf" %>
<fmt:message key="nav.reviews" var="crumb"/>
<div class="app" id="app">
    <%@ include file="/WEB-INF/views/admin/_sidebar.jspf" %>
    <div class="main">
        <%@ include file="/WEB-INF/views/admin/_topbar.jspf" %>
        <main class="page">
            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

            <div class="ph">
                <div><h1><fmt:message key="nav.reviews"/></h1><p><fmt:message key="reviews.admin.intro"/></p></div>
            </div>

            <div class="card">
                <form class="toolbar" method="get" action="${ctx}/admin/reviews" role="search">
                    <label class="tsearch"><svg class="ic"><use href="#i-search"/></svg>
                        <span class="sr-only"><fmt:message key="reviews.admin.search"/></span>
                        <input type="search" name="q" maxlength="100" placeholder="<fmt:message key='reviews.admin.search'/>" value="<c:out value='${q}'/>">
                    </label>
                    <label class="sr-only" for="fStars"><fmt:message key="reviews.admin.rating"/></label>
                    <select class="inp" id="fStars" name="stars" style="width:auto;height:34px">
                        <option value=""><fmt:message key="reviews.admin.allStars"/></option>
                        <c:forEach var="n" begin="1" end="5"><option value="${6 - n}" ${starsFilter == 6 - n ? 'selected' : ''}><fmt:message key="reviews.filterStars"><fmt:param value="${6 - n}"/></fmt:message></option></c:forEach>
                    </select>
                    <label class="sr-only" for="fStatus"><fmt:message key="reviews.admin.status"/></label>
                    <select class="inp" id="fStatus" name="status" style="width:auto;height:34px">
                        <option value=""><fmt:message key="users.allStatuses"/></option>
                        <c:forEach var="s" items="${['VISIBLE','HIDDEN']}"><option value="${s}" ${statusFilter == s ? 'selected' : ''}><fmt:message key="reviews.status.${s}"/></option></c:forEach>
                    </select>
                    <button type="submit" class="btn"><svg class="ic"><use href="#i-filter"/></svg><fmt:message key="users.filter"/></button>
                    <c:if test="${not empty q or starsFilter > 0 or not empty statusFilter}"><a class="btn ghost" href="${ctx}/admin/reviews"><fmt:message key="users.clearFilters"/></a></c:if>
                    <span class="sp"></span>
                    <c:if test="${not canModerate}"><span class="muted hide-s"><fmt:message key="reviews.admin.staffReadOnly"/></span></c:if>
                </form>

                <c:url var="baseUrl" value="/admin/reviews">
                    <c:param name="q" value="${q}"/>
                    <c:param name="stars" value="${starsFilter > 0 ? starsFilter : ''}"/>
                    <c:param name="status" value="${statusFilter}"/>
                </c:url>
                <div class="tbl-wrap">
                    <table class="tbl">
                        <thead>
                        <tr>
                            <th><fmt:message key="reviews.admin.product"/></th>
                            <th><fmt:message key="reviews.admin.customer"/></th>
                            <th><fmt:message key="reviews.admin.rating"/></th>
                            <th><fmt:message key="reviews.admin.content"/></th>
                            <th><fmt:message key="reviews.admin.date"/></th>
                            <th><fmt:message key="reviews.admin.status"/></th>
                            <c:if test="${canModerate}"><th class="act"><span class="sr-only"><fmt:message key="users.actions"/></span></th></c:if>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="r" items="${result.items}">
                            <c:set var="prod" value="${r.orderItem.variant.product}"/>
                            <tr>
                                <td><a class="u" href="${ctx}/products/${prod.slug}" target="_blank" rel="noopener"><b><c:out value="${r.orderItem.productName}"/></b></a>
                                    <c:if test="${not empty r.orderItem.variantDesc}"><br><span class="muted"><c:out value="${r.orderItem.variantDesc}"/></span></c:if></td>
                                <td><c:out value="${r.user.fullName}"/><br><span class="muted mono"><c:out value="${r.user.username}"/></span></td>
                                <td><c:set var="starsValue" value="${r.rating}"/><%@ include file="/WEB-INF/views/common/_stars.jspf" %></td>
                                <td>
                                    <c:if test="${not empty r.content}"><div class="rv-clamp"><c:out value="${r.content}"/></div></c:if>
                                    <c:if test="${not empty r.imageList}">
                                        <div class="rv-thumbs">
                                            <c:forEach var="img" items="${r.imageList}"><a href="${ctx}<c:out value='${img}'/>" target="_blank" rel="noopener"><img src="${ctx}<c:out value='${img}'/>" alt="" loading="lazy"></a></c:forEach>
                                        </div>
                                    </c:if>
                                </td>
                                <td class="mono"><c:out value="${r.createdAtText}"/></td>
                                <td><span class="st ${r.hidden ? 'warning' : 'good'}"><fmt:message key="reviews.status.${r.status}"/></span></td>
                                <c:if test="${canModerate}">
                                    <td class="act">
                                        <form action="${ctx}/admin/reviews/${r.hidden ? 'show' : 'hide'}" method="post" style="margin:0">
                                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="id" value="${r.id}">
                                            <input type="hidden" name="back" value="<c:out value='${backUrl}'/>">
                                            <button type="submit" class="btn"
                                                    data-confirm="<fmt:message key='reviews.confirm.title'/>|<fmt:message key="${r.hidden ? 'reviews.confirm.show' : 'reviews.confirm.hide'}"><fmt:param value="${fn:escapeXml(r.orderItem.productName)}"/></fmt:message>"
                                                    data-confirm-ok="<fmt:message key="${r.hidden ? 'reviews.action.show' : 'reviews.action.hide'}"/>"><fmt:message key="${r.hidden ? 'reviews.action.show' : 'reviews.action.hide'}"/></button>
                                        </form>
                                    </td>
                                </c:if>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty result.items}">
                            <tr><td colspan="7"><div class="empty"><b><fmt:message key="reviews.admin.empty"/></b></div></td></tr>
                        </c:if>
                        </tbody>
                    </table>
                </div>
                <%@ include file="/WEB-INF/views/admin/_pager.jspf" %>
            </div>
        </main>
    </div>
</div>
<%@ include file="/WEB-INF/views/admin/_scripts.jspf" %>
</body>
</html>
