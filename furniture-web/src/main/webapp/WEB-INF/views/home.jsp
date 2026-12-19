<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
    <link href="${ctx}/assets/css/catalog.css" rel="stylesheet">
    <link href="${ctx}/assets/css/page-home.css?v=2" rel="stylesheet">
    <title><fmt:message key="home.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/common/illustrations.jspf" %>
<%@ include file="/WEB-INF/views/common/site-header.jspf" %>

<c:if test="${not empty sessionScope.flash}">
    <div class="wrap page-flash"><%@ include file="/WEB-INF/views/common/flash.jspf" %></div>
</c:if>

<%-- 10/12 (@huy): ô Không gian văn phòng link tới không gian văn phòng đầu tiên có hàng.
     Banner (hero), "Cảm hứng" (F10) và "Mới về" (F2) lấy từ CSDL; chưa có dữ liệu
     thì hiện bản MẪU bên dưới.
     13/12 (@huy): khối Trợ lý chọn đồ thành form thật gửi tới /account/advisor/new (F8). --%>
<main class="hn-home">
  <!-- ============ HERO: chữ bên trái, tranh vòm bên phải (banner do Admin quản lý, F10, thay tranh khi có) ============ -->
  <section class="hn-hero">
    <div class="hn-hero-copy">
      <div class="hn-kick"><fmt:message key="home2.kicker"/></div>
      <h1><fmt:message key="home2.h1a"/><br><em><fmt:message key="home2.h1b"/></em></h1>
      <p><fmt:message key="home2.lead"/></p>
      <div class="hn-cta">
        <a class="btn btn-ink" href="${ctx}/products"><fmt:message key="home2.ctaExplore"/> &rarr;</a>
        <a class="btn btn-line" href="${ctx}/account/advisor/new"><fmt:message key="home2.ctaAsk"/></a>
      </div>
      <div class="hn-stats">
        <div><b><fmt:message key="home2.stat1v"/></b><span><fmt:message key="home2.stat1l"/></span></div>
        <div><b><fmt:message key="home2.stat2v"/></b><span><fmt:message key="home2.stat2l"/></span></div>
        <div><b><fmt:message key="home2.stat3v"/></b><span><fmt:message key="home2.stat3l"/></span></div>
      </div>
    </div>
    <c:choose>
    <c:when test="${not empty banners}">
    <div class="hn-hero-art hero-banners" data-slider aria-roledescription="carousel">
      <c:forEach var="b" items="${banners}" varStatus="st">
        <c:set var="bImg" value="${fn:startsWith(b.imageUrl, '/') ? ctx : ''}${b.imageUrl}"/>
        <c:set var="bLink" value="${fn:startsWith(b.linkUrl, '/') ? ctx : ''}${b.linkUrl}"/>
        <div class="slide ${st.first ? 'on' : ''}" data-slide-item>
          <img src="<c:out value='${bImg}'/>" alt="" ${st.first ? 'fetchpriority="high"' : 'loading="lazy"'}>
          <div class="hero-text">
            <h2><c:out value="${b.title}"/></h2>
            <c:if test="${not empty b.linkUrl}"><a href="<c:out value='${bLink}'/>" class="link"><fmt:message key="home.exploreCollection"/></a></c:if>
          </div>
        </div>
      </c:forEach>
      <c:if test="${fn:length(banners) > 1}">
        <div class="hero-dots">
          <c:forEach var="b" items="${banners}" varStatus="st">
            <button type="button" class="${st.first ? 'on' : ''}" data-slide-to="${st.index}" aria-label="<fmt:message key='home.slide'><fmt:param value='${st.count}'/></fmt:message>"></button>
          </c:forEach>
        </div>
      </c:if>
    </div>
    </c:when>
    <c:otherwise>
    <div class="hn-hero-art">
      <svg viewBox="0 0 560 640" preserveAspectRatio="xMidYMax slice" aria-hidden="true">
        <rect width="560" height="640" fill="#efe3cf"/>
        <circle cx="400" cy="190" r="62" fill="#e8d3a2"/>
        <rect x="170" y="150" width="110" height="130" fill="#fbf8f3"/><rect x="184" y="164" width="82" height="102" fill="#ebd3c5"/>
        <circle cx="225" cy="214" r="26" fill="#b5694a"/>
        <rect y="500" width="560" height="140" fill="#e1cfb0"/>
        <use href="#floorlamp" x="410" y="250" width="120" height="270" style="--c1:#fbf8f3"/>
        <use href="#sofa" x="60" y="330" width="400" height="260" style="--c1:#2f3b32;--c2:#26302a"/>
        <use href="#vase" x="46" y="430" width="70" height="120" style="--c1:#b5694a"/>
      </svg>
    </div>
    </c:otherwise>
    </c:choose>
  </section>

  <!-- ============ KHÔNG GIAN: 3 thẻ vòm ============ -->
  <section class="hn-sec">
    <div class="hn-head">
      <div><div class="hn-kick"><fmt:message key="home2.spacesKick"/></div><h2><fmt:message key="home2.spacesTitle"/></h2></div>
      <p><fmt:message key="home2.spacesLead"/></p>
    </div>
    <div class="hn-arches">
      <c:set var="spHome" value="${navSpaces['HOME']}"/><c:set var="spOffice" value="${navSpaces['OFFICE']}"/><c:set var="spRest" value="${navSpaces['RESTAURANT']}"/>
      <a class="hn-arch a1" href="${ctx}/products<c:if test='${not empty spHome}'>?spaceId=${spHome[0].id}</c:if>">
        <svg viewBox="0 0 400 520" preserveAspectRatio="xMidYMax slice" aria-hidden="true"><circle cx="200" cy="110" r="56" fill="#d9bd85"/><rect y="400" width="400" height="120" fill="#cdb48a"/><use href="#sofa" x="40" y="250" width="320" height="220" style="--c1:#2f3b32;--c2:#26302a"/></svg>
        <div class="cap"><div><b><fmt:message key="space.home"/></b><span><fmt:message key="home2.spHomeSub"/></span></div><i>&#8599;</i></div>
      </a>
      <a class="hn-arch a2" href="${ctx}/products<c:if test='${not empty spOffice}'>?spaceId=${spOffice[0].id}</c:if>">
        <svg viewBox="0 0 400 520" preserveAspectRatio="xMidYMax slice" aria-hidden="true"><path d="M60 250 L160 130 L240 220 L300 160 L350 250 Z" fill="#a9bcb4"/><rect y="420" width="400" height="100" fill="#b9c7b0"/><use href="#desk" x="30" y="260" width="340" height="230" style="--c1:#a9805a;--c2:#f3f2ef"/></svg>
        <div class="cap"><div><b><fmt:message key="space.office"/></b><span><fmt:message key="home2.spOfficeSub"/></span></div><i>&#8599;</i></div>
      </a>
      <a class="hn-arch a3" href="${ctx}/products<c:if test='${not empty spRest}'>?spaceId=${spRest[0].id}</c:if>">
        <svg viewBox="0 0 400 520" preserveAspectRatio="xMidYMax slice" aria-hidden="true"><use href="#pendant" x="140" y="20" width="120" height="150" style="--c1:#fbf8f3;--c2:#d9cfbe"/><rect y="410" width="400" height="110" fill="#d9b5a2"/><use href="#table" x="70" y="250" width="260" height="210" style="--c1:#7a4a2e;--c2:#5b3a1f"/></svg>
        <div class="cap"><div><b><fmt:message key="space.restaurant"/></b><span><fmt:message key="home2.spRestaurantSub"/></span></div><i>&#8599;</i></div>
      </a>
    </div>
  </section>

  <!-- ============ BỘ SƯU TẬP NỔI BẬT (sản phẩm mới nhất) ============ -->
  <section class="hn-sec hn-paper">
    <div class="hn-head">
      <div><div class="hn-kick"><fmt:message key="home2.featKick"/></div><h2><fmt:message key="home2.featTitle"/></h2></div>
      <a class="hn-pill" href="${ctx}/products"><fmt:message key="home.viewAll"/></a>
    </div>
    <div class="products hn-products">
    <c:choose>
    <c:when test="${not empty newProducts}">
      <c:forEach var="p" items="${newProducts}"><%@ include file="/WEB-INF/views/product/_card.jspf" %></c:forEach>
    </c:when>
    <c:otherwise>
      <a class="product" href="${ctx}/products">
        <div class="pic"><svg><use href="#lounge" style="--c1:#b5694a;--c2:#96503a"/></svg>
          <span class="fav" aria-hidden="true">♡</span><span class="quick"><fmt:message key="home.addCart"/></span></div>
        <div class="name"><fmt:message key="home.shellLoungeChair"/></div>
        <div class="meta"><fmt:message key="home.bouclFabricAshWood"/></div>
        <div class="row"><span class="price">5.490.000 ₫</span>
          <span class="swatches"><i style="background:#b5694a"></i><i style="background:#c9a15b"></i><i style="background:#efe9dc"></i><small>+2</small></span></div>
      </a>
      <a class="product" href="${ctx}/products">
        <div class="pic"><svg><use href="#pendant" style="--c1:#c9a15b;--c2:#b8914f"/></svg>
          <span class="fav" aria-hidden="true">♡</span><span class="quick"><fmt:message key="home.addCart"/></span></div>
        <div class="name"><fmt:message key="home.bellPendant40"/></div>
        <div class="meta"><fmt:message key="home.powderCoatedSteel"/></div>
        <div class="row"><span class="price">1.690.000 ₫</span>
          <span class="swatches"><i style="background:#c9a15b"></i><i style="background:#a9bcb4"></i><i style="background:#2f3b32"></i></span></div>
      </a>
      <a class="product" href="${ctx}/products">
        <div class="pic"><svg><use href="#chair" style="--c1:#2f3b32;--c2:#c79a62"/></svg>
          <span class="fav" aria-hidden="true">♡</span><span class="quick"><fmt:message key="home.addCart"/></span></div>
        <div class="name"><fmt:message key="home.haGiangDiningChair"/></div>
        <div class="meta"><fmt:message key="home.ashWoodWovenRattan"/></div>
        <div class="row"><span class="price">1.850.000 ₫</span>
          <span class="swatches"><i style="background:#2f3b32"></i><i style="background:#222"></i><i style="background:#c79a62"></i></span></div>
      </a>
      <a class="product" href="${ctx}/products">
        <div class="pic"><svg><use href="#shelf" style="--c1:#d4a373"/></svg>
          <span class="fav" aria-hidden="true">♡</span><span class="quick"><fmt:message key="home.addCart"/></span></div>
        <div class="name"><fmt:message key="home.threeTierShelf160"/></div>
        <div class="meta"><fmt:message key="home.whiteOakBlackSteel"/></div>
        <div class="row"><span class="price">3.250.000 ₫</span>
          <span class="swatches"><i style="background:#d4a373"></i><i style="background:#6b4a2e"></i></span></div>
      </a>
    </c:otherwise>
    </c:choose>
    </div>
  </section>

  <!-- ============ TRỢ LÝ AI ============ -->
  <section class="hn-ai">
    <div class="hn-ai-in">
      <div>
        <div class="hn-kick"><fmt:message key="home2.aiKick"/></div>
        <h2><fmt:message key="home2.aiTitle"/></h2>
        <p><fmt:message key="home2.aiLead"/></p>
        <div class="chips"><button type="button" class="chip" data-group="HOME" aria-pressed="true"><fmt:message key="space.home"/></button><button type="button" class="chip" data-group="OFFICE" aria-pressed="false"><fmt:message key="space.office"/></button><button type="button" class="chip" data-group="RESTAURANT" aria-pressed="false"><fmt:message key="space.restaurant"/></button></div>
        <form class="ask" id="askForm" method="get" action="${ctx}/account/advisor/new"><input type="hidden" name="group" value="HOME"><label for="askInput" class="sr-only"><fmt:message key="home.describeRoom"/></label><input id="askInput" name="q" maxlength="500" placeholder="<fmt:message key='home.askPlaceholder'/>"><button type="submit"><fmt:message key="home.send"/></button></form>
      </div>
      <div class="hn-chat" aria-hidden="true">
        <div class="hn-chat-top"><span class="av">N</span><div><b><fmt:message key="home2.chatName"/></b><small><i></i><fmt:message key="home2.chatOnline"/></small></div></div>
        <div class="me"><fmt:message key="home2.chatAsk"/></div>
        <div class="bot"><fmt:message key="home2.chatReply"/></div>
        <div class="items">
          <div><u style="background:#e1cdb4"></u><b><fmt:message key="home.shellLoungeChair"/></b><span>5.490.000 ₫</span></div>
          <div><u style="background:#dce2d6"></u><b><fmt:message key="home.bellPendant40"/></b><span>1.690.000 ₫</span></div>
          <div><u style="background:#ebd3c5"></u><b><fmt:message key="home.haGiangDiningChair"/></b><span>1.850.000 ₫</span></div>
        </div>
        <a class="add" href="${ctx}/account/advisor/new" tabindex="-1"><fmt:message key="home2.chatAdd"/> · <fmt:message key="home.bubbleTotal"/></a>
      </div>
    </div>
  </section>

  <!-- ============ THIẾT KẾ PHÒNG 3D ============ -->
  <section class="hn-sec hn-3d">
    <div class="art">
      <svg viewBox="0 0 560 400" aria-hidden="true"><path d="M280 40 L500 150 L280 260 L60 150 Z" fill="#e3cfa8"/><path d="M60 150 L60 90 L280 -20 L280 40 Z" fill="#eadcbf"/><path d="M280 40 L280 -20 L500 90 L500 150 Z" fill="#dcc9a0"/><path d="M280 260 L500 150 L500 200 L280 310 Z" fill="#cdb48a"/><path d="M60 150 L280 260 L280 310 L60 200 Z" fill="#d6bf94"/><path d="M230 130 L330 80 L390 110 L290 160 Z" fill="#2f3b32"/><path d="M290 160 L390 110 L390 134 L290 184 Z" fill="#26302a"/><path d="M130 150 L160 135 L190 150 L160 165 Z" fill="#3c4a3f"/></svg>
    </div>
    <div>
      <div class="hn-kick"><fmt:message key="planner.nav"/></div>
      <h2><fmt:message key="home2.d3Title"/></h2>
      <p class="lead"><fmt:message key="home2.d3Lead"/></p>
      <ul class="steps"><li><i>1</i><fmt:message key="home2.d3s1"/></li><li><i>2</i><fmt:message key="home2.d3s2"/></li><li><i>3</i><fmt:message key="home2.d3s3"/></li></ul>
      <a class="btn btn-ink" href="${ctx}/room-planner"><fmt:message key="home2.d3Cta"/></a>
    </div>
  </section>

  <!-- ============ DỊCH VỤ ============ -->
  <section class="hn-sec hn-paper hn-svc">
    <div class="hn-center"><div class="hn-kick"><fmt:message key="home2.svcKick"/></div><h2><fmt:message key="home2.svcTitle"/></h2></div>
    <div class="hn-cards">
      <a href="${ctx}/trade-in"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M4 12a8 8 0 0113.7-5.6L20 8M20 4v4h-4M20 12a8 8 0 01-13.7 5.6L4 16M4 20v-4h4"/></svg><h3><fmt:message key="tradein.nav"/></h3><p><fmt:message key="home2.svcTradeInD"/></p></a>
      <a href="${ctx}/account/warranty"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M12 3l7 3v5c0 4.5-3 8-7 10-4-2-7-5.5-7-10V6l7-3zM9 12l2 2 4-4"/></svg><h3><fmt:message key="home2.svcWarranty"/></h3><p><fmt:message key="home2.svcWarrantyD"/></p></a>
      <a href="${ctx}/quotes/new"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M6 3h9l4 4v14H6zM14 3v5h5M9 12h7M9 16h7"/></svg><h3><fmt:message key="common.businessQuotes"/></h3><p><fmt:message key="home2.svcQuoteD"/></p></a>
      <a href="${ctx}/appointments/new"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M4 6h16v14H4zM4 10h16M8 3v5M16 3v5"/></svg><h3><fmt:message key="home2.svcAppt"/></h3><p><fmt:message key="home2.svcApptD"/></p></a>
    </div>
  </section>

  <!-- ============ CẢM HỨNG: 1 bài lớn + 2 bài nhỏ ============ -->
  <c:if test="${not empty posts}">
  <section class="hn-sec hn-insp">
    <div class="hn-head"><h2><fmt:message key="home2.inspTitle"/></h2><a class="hn-link" href="${ctx}/posts"><fmt:message key="home.allArticles"/></a></div>
    <div class="hn-insp-grid">
      <c:forEach var="p" items="${posts}" varStatus="st" end="2">
        <a class="hn-post ${st.first ? 'big' : 'sm'} c${st.index}" href="${ctx}/posts/${p.slug}">
          <c:if test="${st.first}">
            <div class="img"><c:choose>
              <c:when test="${not empty p.thumbnail}"><img src="${fn:startsWith(p.thumbnail, '/') ? ctx : ''}<c:out value='${p.thumbnail}'/>" alt="" loading="lazy"></c:when>
              <c:otherwise><svg viewBox="0 0 600 440" preserveAspectRatio="xMidYMax slice" aria-hidden="true"><circle cx="420" cy="140" r="90" fill="#d9bd85"/><use href="#sofa" x="90" y="170" width="420" height="270" style="--c1:#2f3b32;--c2:#26302a"/></svg></c:otherwise>
            </c:choose></div>
          </c:if>
          <div class="txt">
            <small><c:out value="${empty p.space ? '' : p.space.name}"/></small>
            <strong><c:out value="${p.title}"/></strong>
            <span><c:choose><c:when test="${fn:length(p.products) > 0}"><fmt:message key="home2.postProducts"><fmt:param value="${fn:length(p.products)}"/></fmt:message></c:when><c:otherwise><fmt:message key="posts.meta"><fmt:param value="${p.publishedAtText}"/><fmt:param value="${p.readMinutes}"/></fmt:message></c:otherwise></c:choose></span>
          </div>
        </a>
      </c:forEach>
    </div>
  </section>
  </c:if>
</main>

<%@ include file="/WEB-INF/views/common/site-footer.jspf" %>
<%@ include file="/WEB-INF/views/common/scripts.jspf" %>
</body>
</html>
