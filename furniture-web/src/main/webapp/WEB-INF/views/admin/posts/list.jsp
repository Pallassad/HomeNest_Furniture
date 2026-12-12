<%-- Quản lý bài viết (F10, STAFF và ADMIN). Xóa bài đang đăng thì EJB chỉ chuyển sang Đã ẩn. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/admin/_head.jspf" %>
    <title><fmt:message key="posts.admin.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/admin/_icons.jspf" %>
<fmt:message key="common.articles" var="crumb"/>
<div class="app" id="app">
    <%@ include file="/WEB-INF/views/admin/_sidebar.jspf" %>
    <div class="main">
        <%@ include file="/WEB-INF/views/admin/_topbar.jspf" %>
        <main class="page">
            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

            <div class="ph">
                <div><h1><fmt:message key="common.articles"/></h1><p><fmt:message key="posts.admin.intro"/></p></div>
                <div class="ph-act">
                    <a class="btn" href="${ctx}/posts" target="_blank" rel="noopener"><svg class="ic"><use href="#i-eye"/></svg><fmt:message key="posts.admin.viewPublic"/></a>
                    <a class="btn pri" href="${ctx}/admin/posts/new"><svg class="ic"><use href="#i-plus"/></svg><fmt:message key="posts.admin.add"/></a>
                </div>
            </div>

            <div class="card">
                <form class="toolbar" method="get" action="${ctx}/admin/posts" role="search">
                    <label class="tsearch"><svg class="ic"><use href="#i-search"/></svg>
                        <span class="sr-only"><fmt:message key="posts.admin.search"/></span>
                        <input type="search" name="q" maxlength="100" placeholder="<fmt:message key='posts.admin.searchHint'/>" value="<c:out value='${q}'/>">
                    </label>
                    <label class="sr-only" for="fStatus"><fmt:message key="common.status"/></label>
                    <select class="inp" id="fStatus" name="status" style="width:auto;height:34px">
                        <option value=""><fmt:message key="users.allStatuses"/></option>
                        <c:forEach var="s" items="${statuses}"><option value="${s}" ${statusFilter == s ? 'selected' : ''}><fmt:message key="posts.status.${s}"/></option></c:forEach>
                    </select>
                    <button type="submit" class="btn"><svg class="ic"><use href="#i-filter"/></svg><fmt:message key="users.filter"/></button>
                    <c:if test="${not empty q or not empty statusFilter}"><a class="btn ghost" href="${ctx}/admin/posts"><fmt:message key="users.clearFilters"/></a></c:if>
                    <span class="sp"></span>
                    <span class="muted hide-s"><fmt:message key="posts.admin.count"><fmt:param value="${result.total}"/></fmt:message></span>
                </form>

                <div class="tbl-wrap">
                    <table class="tbl">
                        <thead>
                        <tr>
                            <th><fmt:message key="posts.admin.post"/></th>
                            <th><fmt:message key="common.status"/></th>
                            <th><fmt:message key="posts.admin.publishedAt"/></th>
                            <th class="num"><fmt:message key="posts.admin.views"/></th>
                            <th><fmt:message key="posts.admin.author"/></th>
                            <th class="act"><span class="sr-only"><fmt:message key="users.actions"/></span></th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="p" items="${result.items}">
                            <c:set var="stClass" value="${p.status == 'PUBLISHED' ? 'good' : (p.status == 'DRAFT' ? 'info' : 'warning')}"/>
                            <c:set var="delMsg" value="${p.published ? 'posts.admin.confirmDelete.published' : 'posts.admin.confirmDelete.msg'}"/>
                            <tr>
                                <td>
                                    <div class="media-cell">
                                        <c:choose>
                                            <c:when test="${not empty p.thumbnail}"><img class="media-thumb" src="${fn:startsWith(p.thumbnail, '/') ? ctx : ''}<c:out value='${p.thumbnail}'/>" alt="" loading="lazy"></c:when>
                                            <c:otherwise><span class="media-thumb"><svg class="ic"><use href="#i-newspaper"/></svg></span></c:otherwise>
                                        </c:choose>
                                        <div><b><c:out value="${p.title}"/></b><br><span class="muted mono">/posts/<c:out value="${p.slug}"/></span></div>
                                    </div>
                                </td>
                                <td><span class="st ${stClass}"><fmt:message key="posts.status.${p.status}"/></span></td>
                                <td class="mono">${empty p.publishedAtText ? '–' : p.publishedAtText}</td>
                                <td class="num mono"><fmt:formatNumber value="${p.viewCount}"/></td>
                                <td><c:out value="${p.author.fullName}"/></td>
                                <td class="act">
                                    <button type="button" class="row-btn" data-pop="postMenu${p.id}" aria-label="<fmt:message key='posts.admin.actionsFor'><fmt:param value='${fn:escapeXml(p.title)}'/></fmt:message>"><svg class="ic"><use href="#i-ellipsis"/></svg></button>
                                    <div class="pop" id="postMenu${p.id}">
                                        <a href="${ctx}/admin/posts/edit?id=${p.id}"><svg class="ic"><use href="#i-pencil"/></svg><fmt:message key="posts.admin.edit"/></a>
                                        <c:if test="${p.published}">
                                            <a href="${ctx}/posts/${p.slug}" target="_blank" rel="noopener"><svg class="ic"><use href="#i-arrow-up-right"/></svg><fmt:message key="posts.admin.open"/></a>
                                        </c:if>
                                        <form action="${ctx}/admin/posts/status" method="post">
                                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="id" value="${p.id}">
                                            <input type="hidden" name="status" value="${p.published ? 'HIDDEN' : 'PUBLISHED'}">
                                            <button type="submit"><svg class="ic"><use href="#i-${p.published ? 'lock' : 'check'}"/></svg><fmt:message key="${p.published ? 'posts.admin.hide' : 'posts.admin.publish'}"/></button>
                                        </form>
                                        <hr>
                                        <form action="${ctx}/admin/posts/delete" method="post">
                                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="id" value="${p.id}">
                                            <button type="submit" class="danger"
                                                    data-confirm="<fmt:message key='posts.admin.confirmDelete.title'><fmt:param value='${fn:escapeXml(p.title)}'/></fmt:message>|<fmt:message key='${delMsg}'/>"
                                                    data-confirm-ok="<fmt:message key='posts.admin.delete'/>">
                                                <svg class="ic"><use href="#i-x"/></svg><fmt:message key="posts.admin.delete"/>
                                            </button>
                                        </form>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty result.items}">
                            <tr><td colspan="6"><div class="empty"><b><fmt:message key="posts.admin.empty"/></b><a class="u" href="${ctx}/admin/posts/new" style="color:var(--accent-ink)"><fmt:message key="posts.admin.add"/></a></div></td></tr>
                        </c:if>
                        </tbody>
                    </table>
                </div>

                <div class="tfoot">
                    <span>
                        <c:choose>
                            <c:when test="${result.total == 0}"><fmt:message key="users.noResults"/></c:when>
                            <c:otherwise><fmt:message key="users.showing"><fmt:param value="${result.offset + 1}"/><fmt:param value="${result.offset + fn:length(result.items)}"/><fmt:param value="${result.total}"/></fmt:message></c:otherwise>
                        </c:choose>
                    </span>
                    <c:if test="${result.totalPages > 1}">
                        <c:url var="baseUrl" value="/admin/posts">
                            <c:param name="q" value="${q}"/>
                            <c:param name="status" value="${statusFilter}"/>
                        </c:url>
                        <nav class="pager" aria-label="<fmt:message key='users.pagination'/>">
                            <c:choose>
                                <c:when test="${result.hasPrev}"><a class="pg" href="${baseUrl}&amp;page=${result.page - 1}" aria-label="<fmt:message key='users.previousPage'/>">‹</a></c:when>
                                <c:otherwise><span class="pg off">‹</span></c:otherwise>
                            </c:choose>
                            <c:forEach var="n" begin="1" end="${result.totalPages}">
                                <c:choose>
                                    <c:when test="${n == result.page}"><span class="pg on" aria-current="page">${n}</span></c:when>
                                    <c:otherwise><a class="pg" href="${baseUrl}&amp;page=${n}">${n}</a></c:otherwise>
                                </c:choose>
                            </c:forEach>
                            <c:choose>
                                <c:when test="${result.hasNext}"><a class="pg" href="${baseUrl}&amp;page=${result.page + 1}" aria-label="<fmt:message key='posts.admin.nextPage'/>">›</a></c:when>
                                <c:otherwise><span class="pg off">›</span></c:otherwise>
                            </c:choose>
                        </nav>
                    </c:if>
                </div>
            </div>
        </main>
    </div>
</div>
<%@ include file="/WEB-INF/views/admin/_scripts.jspf" %>
</body>
</html>
