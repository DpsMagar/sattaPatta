
(function ($) {
    "use strict";

    /*[ Load page ]
    ===========================================================*/
    $(".animsition").animsition({
        inClass: 'fade-in',
        outClass: 'fade-out',
        inDuration: 1500,
        outDuration: 800,
        linkElement: '.animsition-link',
        loading: true,
        loadingParentElement: 'html',
        loadingClass: 'animsition-loading-1',
        loadingInner: '<div class="loader05"></div>',
        timeout: false,
        timeoutCountdown: 5000,
        onLoadEvent: true,
        browser: [ 'animation-duration', '-webkit-animation-duration'],
        overlay : false,
        overlayClass : 'animsition-overlay-slide',
        overlayParentElement : 'html',
        transition: function(url){ window.location.href = url; }
    });
    
    /*[ Back to top ]
    ===========================================================*/
    var windowH = $(window).height()/2;

    $(window).on('scroll',function(){
        if ($(this).scrollTop() > windowH) {
            $("#myBtn").css('display','flex');
        } else {
            $("#myBtn").css('display','none');
        }
    });

    $('#myBtn').on("click", function(){
        $('html, body').animate({scrollTop: 0}, 300);
    });


    /*==================================================================
    [ Fixed Header ]*/
    var headerDesktop = $('.container-menu-desktop');
    var wrapMenu = $('.wrap-menu-desktop');

    if($('.top-bar').length > 0) {
        var posWrapHeader = $('.top-bar').height();
    }
    else {
        var posWrapHeader = 0;
    }
    

    if($(window).scrollTop() > posWrapHeader) {
        $(headerDesktop).addClass('fix-menu-desktop');
        $(wrapMenu).css('top',0); 
    }  
    else {
        $(headerDesktop).removeClass('fix-menu-desktop');
        $(wrapMenu).css('top',posWrapHeader - $(this).scrollTop()); 
    }

    $(window).on('scroll',function(){
        if($(this).scrollTop() > posWrapHeader) {
            $(headerDesktop).addClass('fix-menu-desktop');
            $(wrapMenu).css('top',0); 
        }  
        else {
            $(headerDesktop).removeClass('fix-menu-desktop');
            $(wrapMenu).css('top',posWrapHeader - $(this).scrollTop()); 
        } 
    });


    /*==================================================================
    [ Menu mobile ]*/
    $('.btn-show-menu-mobile').on('click', function(){
        $(this).toggleClass('is-active');
        $('.menu-mobile').slideToggle();
    });

    var arrowMainMenu = $('.arrow-main-menu-m');

    for(var i=0; i<arrowMainMenu.length; i++){
        $(arrowMainMenu[i]).on('click', function(){
            $(this).parent().find('.sub-menu-m').slideToggle();
            $(this).toggleClass('turn-arrow-main-menu-m');
        })
    }

    $(window).resize(function(){
        if($(window).width() >= 992){
            if($('.menu-mobile').css('display') == 'block') {
                $('.menu-mobile').css('display','none');
                $('.btn-show-menu-mobile').toggleClass('is-active');
            }

            $('.sub-menu-m').each(function(){
                if($(this).css('display') == 'block') { console.log('hello');
                    $(this).css('display','none');
                    $(arrowMainMenu).removeClass('turn-arrow-main-menu-m');
                }
            });
                
        }
    });


    /*==================================================================
    [ Show / hide modal search ]*/
    $('.js-show-modal-search').on('click', function(){
        $('.modal-search-header').addClass('show-modal-search');
        $(this).css('opacity','0');
    });

    $('.js-hide-modal-search').on('click', function(){
        $('.modal-search-header').removeClass('show-modal-search');
        $('.js-show-modal-search').css('opacity','1');
    });

    $('.container-search-header').on('click', function(e){
        e.stopPropagation();
    });


    /*==================================================================
    [ Isotope ]*/
    var $topeContainer = $('.isotope-grid');
    var $filter = $('.filter-tope-group');

    // filter items on button click
    $filter.each(function () {
        $filter.on('click', 'button', function () {
            var filterValue = $(this).attr('data-filter');
            $topeContainer.isotope({filter: filterValue});
        });
        
    });

    // init Isotope
    $(window).on('load', function () {
        var $grid = $topeContainer.each(function () {
            $(this).isotope({
                itemSelector: '.isotope-item',
                layoutMode: 'fitRows',
                percentPosition: true,
                animationEngine : 'best-available',
                masonry: {
                    columnWidth: '.isotope-item'
                }
            });
        });
    });

    var isotopeButton = $('.filter-tope-group button');

    $(isotopeButton).each(function(){
        $(this).on('click', function(){
            for(var i=0; i<isotopeButton.length; i++) {
                $(isotopeButton[i]).removeClass('how-active1');
            }

            $(this).addClass('how-active1');
        });
    });

    /*==================================================================
    [ Filter / Search product ]*/
    $('.js-show-filter').on('click',function(){
        $(this).toggleClass('show-filter');
        $('.panel-filter').slideToggle(400);

        if($('.js-show-search').hasClass('show-search')) {
            $('.js-show-search').removeClass('show-search');
            $('.panel-search').slideUp(400);
        }    
    });

    $('.js-show-search').on('click',function(){
        $(this).toggleClass('show-search');
        $('.panel-search').slideToggle(400);

        if($('.js-show-filter').hasClass('show-filter')) {
            $('.js-show-filter').removeClass('show-filter');
            $('.panel-filter').slideUp(400);
        }    
    });

    function updateProductToolbarIcons($trigger, activeClass) {
        if (!$trigger || $trigger.length === 0) return;

        const isActive = $trigger.hasClass(activeClass);
        const openIcon = activeClass === 'show-filter' ? '.icon-filter' : '.icon-search';
        const closeIcon = activeClass === 'show-filter' ? '.icon-close-filter' : '.icon-close-search';

        $trigger.find(openIcon).toggleClass('dis-none', isActive);
        $trigger.find(closeIcon).toggleClass('dis-none', !isActive);
    }

    updateProductToolbarIcons($('.js-show-filter'), 'show-filter');
    updateProductToolbarIcons($('.js-show-search'), 'show-search');

    $('.js-show-filter').on('click', function () {
        updateProductToolbarIcons($(this), 'show-filter');
        updateProductToolbarIcons($('.js-show-search'), 'show-search');
    });

    $('.js-show-search').on('click', function () {
        updateProductToolbarIcons($(this), 'show-search');
        updateProductToolbarIcons($('.js-show-filter'), 'show-filter');
    });

    /*==================================================================
    [ Product listing page ]*/
    function normalizeListingText(value) {
        return String(value == null ? '' : value)
            .trim()
            .toLowerCase()
            .replace(/[^a-z0-9]+/g, ' ');
    }

    function normalizeCategoryKey(value) {
        const normalized = normalizeListingText(value);
        if (!normalized) return 'other';
        if (normalized.indexOf('access') >= 0 || normalized.indexOf('bag') >= 0 || normalized.indexOf('shoe') >= 0 || normalized.indexOf('jewel') >= 0) return 'accessory';
        if (normalized.indexOf('outer') >= 0 || normalized.indexOf('jacket') >= 0 || normalized.indexOf('coat') >= 0 || normalized.indexOf('hoodie') >= 0) return 'outerwear';
        if (normalized.indexOf('dress') >= 0) return 'dress';
        if (normalized.indexOf('pant') >= 0 || normalized.indexOf('jean') >= 0 || normalized.indexOf('short') >= 0 || normalized.indexOf('skirt') >= 0 || normalized.indexOf('bottom') >= 0) return 'bottom';
        if (normalized.indexOf('shirt') >= 0 || normalized.indexOf('top') >= 0 || normalized.indexOf('tee') >= 0 || normalized.indexOf('blouse') >= 0 || normalized.indexOf('sweater') >= 0) return 'top';
        return 'other';
    }

    function parsePriceValue(value) {
        const numeric = String(value == null ? '' : value).replace(/[^0-9.]/g, '');
        return numeric ? Number(numeric) : 0;
    }

    function matchesPriceRange(price, range) {
        if (!range || range === 'all') return true;
        if (range.indexOf('+') > -1) {
            return price >= Number(range.replace('+', ''));
        }

        const parts = range.split('-');
        if (parts.length !== 2) return true;

        const min = Number(parts[0]);
        const max = Number(parts[1]);
        return price >= min && price <= max;
    }

    function sanitizeProductFilterValue(value, allowedValues, fallbackValue) {
        const normalized = String(value == null ? '' : value).trim().toLowerCase();
        return allowedValues.indexOf(normalized) >= 0 ? normalized : fallbackValue;
    }

    function escapeProductAttribute(value) {
        return String(value == null ? '' : value)
            .replace(/&/g, '&amp;')
            .replace(/"/g, '&quot;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;');
    }

    function escapeProductHtml(value) {
        return String(value == null ? '' : value)
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;');
    }

    function productCardHtml(product) {
        const id = product.id || '';
        const name = product.name || 'Product Name';
        const price = product.priceDisplay || 'NPR 0';
        const primaryImage = product.primaryImage || '/images/product-01.jpg';
        const secondaryImage = product.secondaryImage || primaryImage;
        const detailUrl = product.detailUrl || ('/product-detail?id=' + encodeURIComponent(id));
        const classes = product.collectionClasses || '';
        const dataAttributes = [
            'data-item-id="' + escapeProductAttribute(id) + '"',
            'data-item-name="' + escapeProductAttribute(name) + '"',
            'data-item-price="' + escapeProductAttribute(price) + '"',
            'data-item-image="' + escapeProductAttribute(primaryImage) + '"',
            'data-item-image-secondary="' + escapeProductAttribute(secondaryImage) + '"',
            'data-item-description="' + escapeProductAttribute(product.description || '') + '"',
            'data-item-category="' + escapeProductAttribute(product.category || '') + '"',
            'data-item-gender="' + escapeProductAttribute(product.gender || '') + '"',
            'data-item-type="' + escapeProductAttribute(product.listingType || '') + '"',
            'data-item-age="' + escapeProductAttribute(product.itemAgeLabel || '') + '"',
            'data-item-seller="' + escapeProductAttribute(product.sellerName || '') + '"',
            'data-item-detail-url="' + escapeProductAttribute(detailUrl) + '"'
        ].join(' ');

        return '<div class="col-sm-6 col-md-4 col-lg-3 p-b-35 isotope-item js-product-card ' + escapeProductAttribute(classes) + '" ' + dataAttributes + '>'
            + '<div class="block2">'
            + '<div class="block2-pic hov-img0">'
            + '<img src="' + escapeProductAttribute(primaryImage) + '" alt="IMG-PRODUCT">'
            + '<a href="/" class="block2-btn flex-c-m stext-103 cl2 size-102 bg0 bor2 hov-btn1 p-lr-15 trans-04 js-show-modal1" ' + dataAttributes + '>Quick View</a>'
            + '</div>'
            + '<div class="block2-txt flex-w flex-t p-t-14">'
            + '<div class="block2-txt-child1 flex-col-l ">'
            + '<a href="' + escapeProductAttribute(detailUrl) + '" class="stext-104 cl4 hov-cl1 trans-04 js-name-b2 p-b-6">' + escapeProductHtml(name) + '</a>'
            + '<span class="stext-105 cl3">' + escapeProductHtml(price) + '</span>'
            + '</div>'
            + '<div class="block2-txt-child2 flex-r p-t-3">'
            + '<a href="/" class="btn-addwish-b2 dis-block pos-relative js-addwish-b2" data-item-id="' + escapeProductAttribute(id) + '" data-item-name="' + escapeProductAttribute(name) + '">'
            + '<img class="icon-heart1 dis-block trans-04" src="/images/icons/icon-heart-01.png" alt="ICON">'
            + '<img class="icon-heart2 dis-block trans-04 ab-t-l" src="/images/icons/icon-heart-02.png" alt="ICON">'
            + '</a>'
            + '</div>'
            + '</div>'
            + '</div>'
            + '</div>';
    }

    function appendProductCards($grid, products) {
        const nextCards = products.map(function (product) {
            return $(productCardHtml(product))[0];
        });

        if (nextCards.length === 0) return nextCards;

        $grid.append(nextCards);

        if ($grid.data('isotope')) {
            $grid.isotope('appended', $(nextCards));
        }

        return nextCards;
    }

    function initializeProductListingPage() {
        const $page = $('[data-product-listing-page="true"]').first();
        if ($page.length === 0) return;

        const $grid = $page.find('.isotope-grid').first();
        let $cards = $grid.find('.js-product-card');
        const pageLimit = Math.max(1, Number($page.data('productLimit')) || 8);
        let hasMoreProducts = String($page.data('hasMoreProducts')) === 'true';
        let productTotal = Math.max($cards.length, Number($page.data('productTotal')) || $cards.length);
        let isLoadingProducts = false;

        function readProductCard(card, index) {
            const $card = $(card);
            return {
                index: index,
                element: card,
                name: String($card.data('itemName') || ''),
                seller: String($card.data('itemSeller') || ''),
                category: String($card.data('itemCategory') || ''),
                gender: String($card.data('itemGender') || ''),
                type: String($card.data('itemType') || ''),
                price: parsePriceValue($card.data('itemPrice'))
            };
        }

        let originalCards = $cards.get().map(function (card, index) {
            return readProductCard(card, index);
        });

        const state = {
            search: '',
            sort: 'default',
            priceRange: 'all',
            category: 'all',
            visibleCount: pageLimit
        };

        const allowedSortValues = ['default', 'name-asc', 'name-desc', 'newest', 'price-asc', 'price-desc'];
        const allowedPriceRanges = ['all', '0-999', '1000-2499', '2500-4999', '5000-9999', '10000+'];
        const allowedCategories = ['all', 'top', 'bottom', 'outerwear', 'dress', 'accessory'];

        const $searchInput = $page.find('.js-product-search-input').first();
        const $summary = $page.find('.js-product-results-summary').first();
        const $emptyState = $page.find('.js-product-empty-state').first();
        const $loadMore = $page.find('.js-product-load-more').first();
        const $collectionLinks = $page.find('.js-product-collection-link');

        function readStateFromUrl() {
            const params = new URLSearchParams(window.location.search);
            state.search = normalizeListingText(params.get('q'));
            state.sort = sanitizeProductFilterValue(params.get('sort'), allowedSortValues, 'default');
            state.priceRange = sanitizeProductFilterValue(params.get('price'), allowedPriceRanges, 'all');
            state.category = sanitizeProductFilterValue(params.get('category'), allowedCategories, 'all');
            state.visibleCount = pageLimit;
        }

        function writeStateToUrl() {
            const params = new URLSearchParams(window.location.search);
            const selectedCollection = String($page.data('selectedCollection') || 'all').trim().toLowerCase();

            if (selectedCollection && selectedCollection !== 'all') {
                params.set('collection', selectedCollection);
            } else {
                params.delete('collection');
            }

            if (state.search) {
                params.set('q', state.search);
            } else {
                params.delete('q');
            }

            if (state.sort !== 'default') {
                params.set('sort', state.sort);
            } else {
                params.delete('sort');
            }

            if (state.priceRange !== 'all') {
                params.set('price', state.priceRange);
            } else {
                params.delete('price');
            }

            if (state.category !== 'all') {
                params.set('category', state.category);
            } else {
                params.delete('category');
            }

            const nextUrl = window.location.pathname + (params.toString() ? '?' + params.toString() : '') + window.location.hash;
            window.history.replaceState({}, '', nextUrl);
            syncCollectionLinks(params);
        }

        function syncCollectionLinks(baseParams) {
            $collectionLinks.each(function () {
                const $link = $(this);
                const collection = String($link.data('collection') || 'all').trim().toLowerCase();
                const params = new URLSearchParams(baseParams.toString());

                if (collection && collection !== 'all') {
                    params.set('collection', collection);
                } else {
                    params.delete('collection');
                }

                $link.attr('href', window.location.pathname + (params.toString() ? '?' + params.toString() : ''));
            });
        }

        function setActiveInGroup(selector, $active) {
            const $items = $page.find(selector);
            $items.removeClass('filter-link-active');
            $active.addClass('filter-link-active');
        }

        function compareItems(left, right) {
            switch (state.sort) {
                case 'name-asc':
                    return left.name.localeCompare(right.name);
                case 'name-desc':
                    return right.name.localeCompare(left.name);
                case 'price-asc':
                    return left.price - right.price;
                case 'price-desc':
                    return right.price - left.price;
                case 'newest':
                    return right.index - left.index;
                default:
                    return left.index - right.index;
            }
        }

        function matchesSearch(item) {
            if (!state.search) return true;
            const haystack = normalizeListingText([item.name, item.seller, item.category, item.gender, item.type].join(' '));
            return haystack.indexOf(state.search) >= 0;
        }

        function matchesCategory(item) {
            if (state.category === 'all') return true;
            return normalizeCategoryKey(item.category) === state.category;
        }

        function hasActiveLocalFilters() {
            return state.search !== ''
                || state.priceRange !== 'all'
                || state.category !== 'all';
        }

        function applyProductListingState() {
            const filtered = originalCards
                .filter(function (item) {
                    return matchesSearch(item)
                        && matchesPriceRange(item.price, state.priceRange)
                        && matchesCategory(item);
                })
                .sort(compareItems);

            $grid.append(filtered.map(function (item) { return item.element; }));

            $cards.each(function () {
                $(this).addClass('dis-none');
            });

            filtered.slice(0, state.visibleCount).forEach(function (item) {
                $(item.element).removeClass('dis-none');
            });

            const shownCount = Math.min(filtered.length, state.visibleCount);
            const totalCount = hasMoreProducts && !hasActiveLocalFilters()
                ? Math.max(productTotal, filtered.length)
                : filtered.length;
            $summary.text('Showing ' + shownCount + ' of ' + totalCount + ' product' + (totalCount === 1 ? '' : 's'));
            $emptyState.toggleClass('dis-none', filtered.length !== 0);
            $loadMore.toggleClass('dis-none', !hasMoreProducts || hasActiveLocalFilters());
            writeStateToUrl();
        }

        function appendProducts(products) {
            const nextCards = appendProductCards($grid, products);

            if (nextCards.length === 0) return;

            $cards = $grid.find('.js-product-card');
            nextCards.forEach(function (card) {
                originalCards.push(readProductCard(card, originalCards.length));
            });
        }

        function loadMoreProducts() {
            if (isLoadingProducts || !hasMoreProducts) return;

            isLoadingProducts = true;
            $loadMore.prop('disabled', true).text('Loading...');

            const params = new URLSearchParams();
            const selectedCollection = String($page.data('selectedCollection') || 'all').trim().toLowerCase();
            params.set('collection', selectedCollection || 'all');
            params.set('offset', String(originalCards.length));
            params.set('limit', String(pageLimit));

            $.getJSON('/api/products?' + params.toString())
                .done(function (response) {
                    appendProducts(response.products || []);
                    hasMoreProducts = Boolean(response.hasMore);
                    productTotal = Math.max(originalCards.length, Number(response.total) || productTotal);
                    state.visibleCount = originalCards.length;
                    applyProductListingState();
                })
                .fail(function () {
                    $loadMore.removeClass('dis-none');
                })
                .always(function () {
                    isLoadingProducts = false;
                    $loadMore.prop('disabled', false).text('Load More');
                });
        }

        $searchInput.on('input', function () {
            state.search = normalizeListingText($(this).val());
            state.visibleCount = originalCards.length;
            applyProductListingState();
        });

        $searchInput.on('keydown', function (event) {
            if (event.key !== 'Enter') return;
            event.preventDefault();
            state.search = normalizeListingText($(this).val());
            state.visibleCount = originalCards.length;
            applyProductListingState();
        });

        $page.find('.js-submit-product-search').on('click', function () {
            state.search = normalizeListingText($searchInput.val());
            state.visibleCount = originalCards.length;
            applyProductListingState();
        });

        $page.find('.js-product-sort').on('click', function () {
            state.sort = String($(this).data('sort') || 'default');
            state.visibleCount = originalCards.length;
            setActiveInGroup('.js-product-sort', $(this));
            applyProductListingState();
        });

        $page.find('.js-product-price').on('click', function () {
            state.priceRange = String($(this).data('priceRange') || 'all');
            state.visibleCount = originalCards.length;
            setActiveInGroup('.js-product-price', $(this));
            applyProductListingState();
        });

        $page.find('.js-product-category').on('click', function () {
            state.category = String($(this).data('categoryFilter') || 'all');
            state.visibleCount = originalCards.length;
            setActiveInGroup('.js-product-category', $(this));
            applyProductListingState();
        });

        $page.find('.js-reset-product-filters').on('click', function () {
            state.search = '';
            state.sort = 'default';
            state.priceRange = 'all';
            state.category = 'all';
            state.visibleCount = originalCards.length;

            $searchInput.val('');
            setActiveInGroup('.js-product-sort', $page.find('.js-product-sort[data-sort="default"]').first());
            setActiveInGroup('.js-product-price', $page.find('.js-product-price[data-price-range="all"]').first());
            setActiveInGroup('.js-product-category', $page.find('.js-product-category[data-category-filter="all"]').first());
            applyProductListingState();
        });

        $loadMore.on('click', function () {
            loadMoreProducts();
        });

        readStateFromUrl();
        $searchInput.val(state.search);
        setActiveInGroup('.js-product-sort', $page.find('.js-product-sort[data-sort="' + state.sort + '"]').first());
        setActiveInGroup('.js-product-price', $page.find('.js-product-price[data-price-range="' + state.priceRange + '"]').first());
        setActiveInGroup('.js-product-category', $page.find('.js-product-category[data-category-filter="' + state.category + '"]').first());
        applyProductListingState();
    }

    initializeProductListingPage();

    function initializeHomeProductListingPage() {
        const $page = $('[data-home-product-listing-page="true"]').first();
        if ($page.length === 0) return;

        const $grid = $page.find('.isotope-grid').first();
        const $loadMore = $page.find('.js-home-product-load-more').first();
        const pageLimit = 8;
        let hasMoreProducts = String($page.data('hasMoreProducts')) === 'true';
        let isLoadingProducts = false;

        function loadedCount() {
            return $grid.find('.js-product-card').length;
        }

        function updateLoadMoreVisibility() {
            $loadMore.toggleClass('dis-none', !hasMoreProducts);
        }

        function loadMoreProducts() {
            if (isLoadingProducts || !hasMoreProducts) return;

            isLoadingProducts = true;
            $loadMore.prop('disabled', true).text('Loading...');

            const params = new URLSearchParams();
            params.set('collection', 'all');
            params.set('offset', String(loadedCount()));
            params.set('limit', String(pageLimit));

            $.getJSON('/api/products?' + params.toString())
                .done(function (response) {
                    appendProductCards($grid, response.products || []);
                    hasMoreProducts = Boolean(response.hasMore);
                    updateLoadMoreVisibility();
                })
                .fail(function () {
                    $loadMore.removeClass('dis-none');
                })
                .always(function () {
                    isLoadingProducts = false;
                    $loadMore.prop('disabled', false).text('Load More');
                });
        }

        $loadMore.on('click', function () {
            loadMoreProducts();
        });

        updateLoadMoreVisibility();
    }

    initializeHomeProductListingPage();




    /*==================================================================
    [ Cart ]*/
    $('.js-show-cart').on('click',function(){
        if (!isLoggedIn()) {
            redirectToLogin();
            return;
        }
        loadCartSummary();
        $('.js-panel-cart').addClass('show-header-cart');
    });

    $('.js-hide-cart').on('click',function(){
        $('.js-panel-cart').removeClass('show-header-cart');
    });

    /*==================================================================
    [ Favorites ]*/
    $('.js-show-favorites').on('click',function(){
        if (!isLoggedIn()) {
            redirectToLogin();
            return;
        }
        loadFavoriteSummary();
        $('.js-panel-favorites').addClass('show-header-cart');
    });

    $('.js-hide-favorites').on('click',function(){
        $('.js-panel-favorites').removeClass('show-header-cart');
    });

    /*==================================================================
    [ Cart ]*/
    $('.js-show-sidebar').on('click',function(){
        $('.js-sidebar').addClass('show-sidebar');
    });

    $('.js-hide-sidebar').on('click',function(){
        $('.js-sidebar').removeClass('show-sidebar');
    });

    /*==================================================================
    [ +/- num product ]*/
    $('.btn-num-product-down').on('click', function(){
        var numProduct = Number($(this).next().val());
        if(numProduct > 0) $(this).next().val(numProduct - 1);
    });

    $('.btn-num-product-up').on('click', function(){
        var numProduct = Number($(this).prev().val());
        $(this).prev().val(numProduct + 1);
    });

    /*==================================================================
    [ Rating ]*/
    $('.wrap-rating').each(function(){
        var item = $(this).find('.item-rating');
        var rated = -1;
        var input = $(this).find('input');
        $(input).val(0);

        $(item).on('mouseenter', function(){
            var index = item.index(this);
            var i = 0;
            for(i=0; i<=index; i++) {
                $(item[i]).removeClass('zmdi-star-outline');
                $(item[i]).addClass('zmdi-star');
            }

            for(var j=i; j<item.length; j++) {
                $(item[j]).addClass('zmdi-star-outline');
                $(item[j]).removeClass('zmdi-star');
            }
        });

        $(item).on('click', function(){
            var index = item.index(this);
            rated = index;
            $(input).val(index+1);
        });

        $(this).on('mouseleave', function(){
            var i = 0;
            for(i=0; i<=rated; i++) {
                $(item[i]).removeClass('zmdi-star-outline');
                $(item[i]).addClass('zmdi-star');
            }

            for(var j=i; j<item.length; j++) {
                $(item[j]).addClass('zmdi-star-outline');
                $(item[j]).removeClass('zmdi-star');
            }
        });
    });
    
    /*==================================================================
    [ Show modal1 ]*/
    $('.js-show-modal1').on('click',async function(e){
        e.preventDefault();
        await bindSelectedProductToModal($(this));
        $('.js-modal1').addClass('show-modal1');
    });

    $('.js-hide-modal1').on('click',function(){
        $('.js-modal1').removeClass('show-modal1');
    });

    /*==================================================================
    [ Customer collections ]*/
    function isLoggedIn() {
        return String(($('body').attr('data-logged-in') || '')).toLowerCase() === 'true';
    }

    function redirectToLogin() {
        window.location.href = '/login';
    }

    function escapeHtml(value) {
        return String(value == null ? '' : value)
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;')
            .replace(/'/g, '&#39;');
    }

    function notifySuccess(title, message) {
        if (typeof swal === 'function') {
            swal(title, message, 'success');
            return;
        }
        window.alert(title + ' ' + message);
    }

    function notifyError(message) {
        if (typeof swal === 'function') {
            swal('Oops', message, 'error');
            return;
        }
        window.alert(message);
    }

    async function requestJson(url, method) {
        const response = await fetch(url, { method: method || 'GET', credentials: 'same-origin' });
        if (response.redirected && response.url && response.url.toLowerCase().includes('/login')) {
            redirectToLogin();
            return null;
        }
        if (!response.ok) {
            throw new Error('Request failed');
        }
        return await response.json();
    }

    function setCount(selector, value) {
        const count = Number(value || 0);
        $(selector).attr('data-notify', count);
    }

    function renderCart(summary) {
        if (!summary) return;

        setCount('.js-cart-count', summary.totalCount);

        const $panel = $('.js-panel-cart').first();
        if ($panel.length === 0) return;

        const items = Array.isArray(summary.items) ? summary.items : [];
        const $list = $panel.find('.header-cart-wrapitem').first();
        if ($list.length === 0) return;

        if (items.length === 0) {
            $list.html('<li class="header-cart-item flex-w flex-t m-b-12"><div class="header-cart-item-txt p-t-8"><span class="header-cart-item-info">Your cart is empty.</span></div></li>');
        } else {
            const html = items.map(function (item) {
                return '<li class="header-cart-item flex-w flex-t m-b-12">' +
                    '<div class="header-cart-item-img"><img src="' + escapeHtml(item.imageUrl || '/images/product-01.jpg') + '" alt="IMG"></div>' +
                    '<div class="header-cart-item-txt p-t-8">' +
                    '<div class="header-cart-item-head">' +
                    '<a href="/product-detail?id=' + encodeURIComponent(item.itemId) + '" class="header-cart-item-name m-b-18 hov-cl1 trans-04">' + escapeHtml(item.name) + '</a>' +
                    '<button type="button" class="header-cart-remove js-remove-cart-item" data-cart-item-id="' + encodeURIComponent(item.id) + '" data-item-name="' + escapeHtml(item.name) + '">Remove</button>' +
                    '</div>' +
                    '<span class="header-cart-item-info">' + escapeHtml(item.priceDisplay || 'NPR 0') + '</span>' +
                    '</div></li>';
            }).join('');
            $list.html(html);
        }

        const total = summary.totalDisplay || 'NPR 0';
        $panel.find('.header-cart-total').first().text('Total: ' + total);
    }

    function renderCartPage(summary) {
        const $page = $('.compact-cart-page').first();
        if ($page.length === 0 || !summary) return;

        const items = Array.isArray(summary.items) ? summary.items : [];
        if (items.length === 0) {
            window.location.reload();
            return;
        }

        const $table = $page.find('.table-shopping-cart').first();
        if ($table.length === 0) {
            window.location.reload();
            return;
        }

        const rowsHtml = items.map(function (item) {
            const itemStatus = String(item.itemStatus || '').trim().toUpperCase();
            const isSold = itemStatus === 'SOLD';
            const availabilityLabel = isSold ? 'Sold' : 'Available';
            const availabilityClass = isSold ? ' cl12' : ' cl11';
            const priceDisplay = escapeHtml(item.priceDisplay || 'NPR 0');

            return '<tr class="table_row">' +
                '<td class="column-1"><div class="how-itemcart1"><img src="' + escapeHtml(item.imageUrl || '/images/product-01.jpg') + '" alt="IMG"></div></td>' +
                '<td class="column-2"><a href="/product-detail?id=' + encodeURIComponent(item.itemId) + '" class="cl2 hov-cl1 trans-04">' + escapeHtml(item.name) + '</a></td>' +
                '<td class="column-3">' + priceDisplay + '</td>' +
                '<td class="column-4"><span class="' + availabilityClass.trim() + '">' + availabilityLabel + '</span></td>' +
                '<td class="column-5">' + priceDisplay + '</td>' +
                '<td class="column-6"><button type="button" class="cart-remove-btn js-remove-cart-item" data-cart-item-id="' + encodeURIComponent(item.id) + '" data-item-name="' + escapeHtml(item.name) + '">Remove</button></td>' +
                '</tr>';
        }).join('');

        $table.find('.table_row').remove();
        $table.append(rowsHtml);
        $page.find('.js-cart-total-display').text(summary.totalDisplay || 'NPR 0');

        const hasAvailableItems = items.some(function (item) {
            return String(item.itemStatus || '').trim().toUpperCase() !== 'SOLD';
        });
        const $checkoutButton = $page.find('.js-cart-checkout-btn').first();
        $checkoutButton.prop('disabled', !hasAvailableItems);
        $checkoutButton.css({
            opacity: hasAvailableItems ? '' : '0.6',
            cursor: hasAvailableItems ? '' : 'not-allowed'
        });

        let $availabilityNote = $page.find('.js-cart-availability-note').first();
        if ($availabilityNote.length === 0) {
            $availabilityNote = $('<p class="stext-111 cl6 p-b-20 js-cart-availability-note"></p>');
            $checkoutButton.before($availabilityNote);
        }

        if (hasAvailableItems) {
            $availabilityNote.addClass('dis-none').text('');
        } else {
            $availabilityNote.removeClass('dis-none').text('All items in your cart are sold. Add an available item to continue checkout.');
        }
    }

    function renderFavorites(summary) {
        if (!summary) return;

        setCount('.js-favorite-count', summary.totalCount);

        const items = Array.isArray(summary.items) ? summary.items : [];
        const $list = $('.js-favorites-wrapitem').first();
        if ($list.length === 0) return;

        if (items.length === 0) {
            $list.html('<li class="header-cart-item flex-w flex-t m-b-12"><div class="header-cart-item-txt p-t-8"><span class="header-cart-item-info">No favorites yet.</span></div></li>');
        } else {
            const html = items.map(function (item) {
                return '<li class="header-cart-item flex-w flex-t m-b-12">' +
                    '<div class="header-cart-item-img"><img src="' + escapeHtml(item.imageUrl || '/images/product-01.jpg') + '" alt="IMG"></div>' +
                    '<div class="header-cart-item-txt p-t-8">' +
                    '<div class="header-cart-item-head">' +
                    '<a href="/product-detail?id=' + encodeURIComponent(item.itemId) + '" class="header-cart-item-name m-b-18 hov-cl1 trans-04">' + escapeHtml(item.name) + '</a>' +
                    '<button type="button" class="header-cart-remove js-remove-favorite-item" data-favorite-item-id="' + encodeURIComponent(item.id) + '" data-item-name="' + escapeHtml(item.name) + '">Remove</button>' +
                    '</div>' +
                    '<span class="header-cart-item-info">' + escapeHtml(item.priceDisplay || 'NPR 0') + '</span>' +
                    '</div></li>';
            }).join('');
            $list.html(html);
        }

        $('.js-favorites-total').text('Total: ' + (summary.totalDisplay || '0 item(s)'));
    }

    async function loadCartSummary() {
        if (!isLoggedIn()) return;
        try {
            const summary = await requestJson('/account/cart', 'GET');
            renderCart(summary);
        } catch (error) {
            console.error(error);
        }
    }

    async function loadFavoriteSummary() {
        if (!isLoggedIn()) return;
        try {
            const summary = await requestJson('/account/favorites', 'GET');
            renderFavorites(summary);
        } catch (error) {
            console.error(error);
        }
    }

    function resolveItemId($trigger) {
        const direct = Number($trigger.data('itemId'));
        if (direct) return direct;

        const fromCard = Number($trigger.closest('.js-product-card').data('itemId'));
        if (fromCard) return fromCard;

        const fromModal = Number($('.js-modal1').data('selectedItemId'));
        if (fromModal) return fromModal;

        return null;
    }

    function resolveItemName($trigger) {
        return $trigger.data('itemName')
            || $trigger.closest('.js-product-card').data('itemName')
            || $('.js-modal1').data('selectedItemName')
            || $trigger.closest('.block2-txt').find('.js-name-b2').first().text().trim()
            || $('.js-modal1 .js-name-detail').first().text().trim()
            || 'Item';
    }

    function updateQuickViewState(message, isError) {
        const $state = $('.js-quick-view-loading').first();
        if ($state.length === 0) return;

        if (!message) {
            $state.removeClass('is-visible is-error').text('');
            return;
        }

        $state
            .toggleClass('is-error', !!isError)
            .addClass('is-visible')
            .text(message);
    }

    function normalizeText(value, fallback) {
        const text = String(value == null ? '' : value).trim();
        return text || fallback;
    }

    function bindQuickViewImages(primaryImage, secondaryImage) {
        const fallbackImage = primaryImage || '/images/product-01.jpg';
        const images = [];

        [primaryImage, secondaryImage].forEach(function (image) {
            const normalized = normalizeText(image, '');
            if (normalized && images.indexOf(normalized) === -1) {
                images.push(normalized);
            }
        });

        if (images.length === 0) {
            images.push(fallbackImage);
        }

        const $mainImage = $('.js-quick-view-main-image').first();
        const $mainLink = $('.js-quick-view-main-link').first();
        const $thumbs = $('.js-quick-view-thumbs').first();

        const setActiveImage = function (image, button) {
            $mainImage.attr('src', image);
            $mainLink.attr('href', image);
            $thumbs.find('.quick-view-thumb').removeClass('is-active');
            if (button) {
                $(button).addClass('is-active');
            } else {
                $thumbs.find('.quick-view-thumb').first().addClass('is-active');
            }
        };

        const thumbsHtml = images.map(function (image, index) {
            return '<button type="button" class="quick-view-thumb' + (index === 0 ? ' is-active' : '') + '" data-image="' + image + '">' +
                '<img src="' + image + '" alt="Item image">' +
                '</button>';
        }).join('');

        $thumbs.html(thumbsHtml);
        setActiveImage(images[0]);

        $thumbs.find('.quick-view-thumb').on('click', function () {
            const image = $(this).data('image');
            if (!image) return;
            setActiveImage(String(image), this);
        });
    }

    function renderQuickView(data, fallback) {
        const itemId = Number(data && data.id ? data.id : fallback.itemId);
        const itemName = normalizeText(data && data.name, fallback.itemName || 'Item');
        const itemPrice = normalizeText(data && data.priceDisplay, fallback.itemPrice || 'NPR 0');
        const primaryImage = normalizeText(data && data.primaryImage, fallback.itemImage || '/images/product-01.jpg');
        const secondaryImage = normalizeText(data && data.secondaryImage, fallback.itemImageSecondary || primaryImage);
        const description = normalizeText(data && data.description, fallback.itemDescription || 'Pre-loved piece ready for a new owner.');
        const category = normalizeText(data && data.category, fallback.itemCategory || 'Other Items');
        const gender = normalizeText(data && data.gender, fallback.itemGender || 'Unisex');
        const listingType = normalizeText(data && data.listingType, fallback.itemType || 'SELL');
        const age = normalizeText(data && data.itemAgeLabel, fallback.itemAge || 'Age not specified');
        const seller = normalizeText(data && data.sellerName, fallback.itemSeller || 'Community Seller');
        if (itemId) {
            $('.js-modal1').data('selectedItemId', itemId);
            $('.js-addcart-detail, .js-addwish-detail').attr('data-item-id', itemId);
        }

        $('.js-modal1').data('selectedItemName', itemName);
        $('.js-addcart-detail, .js-addwish-detail').attr('data-item-name', itemName);
        $('.js-proceed-checkout').attr('data-item-id', itemId || '').attr('data-item-name', itemName);
        $('.js-modal1 .js-name-detail').first().text(itemName);
        $('.js-modal1 .mtext-106').first().text(itemPrice);
        $('.js-quick-view-description').first().text(description);
        $('.js-quick-view-listing-type').first().text(listingType);
        $('.js-quick-view-category').first().text(category);
        $('.js-quick-view-category-text').first().text(category);
        $('.js-quick-view-gender').first().text(gender);
        $('.js-quick-view-age').first().text(age);
        $('.js-quick-view-seller').first().text(seller);

        bindQuickViewImages(primaryImage, secondaryImage);
        updateQuickViewState('', false);
    }

    async function bindSelectedProductToModal($trigger) {
        const $card = $trigger.closest('.js-product-card');
        const itemId = Number($trigger.data('itemId') || $card.data('itemId'));
        const fallback = {
            itemId: itemId,
            itemName: $trigger.data('itemName') || $card.data('itemName'),
            itemPrice: $trigger.data('itemPrice') || $card.data('itemPrice'),
            itemImage: $trigger.data('itemImage') || $card.data('itemImage'),
            itemImageSecondary: $trigger.data('itemImageSecondary') || $card.data('itemImageSecondary'),
            itemDescription: $trigger.data('itemDescription') || $card.data('itemDescription'),
            itemCategory: $trigger.data('itemCategory') || $card.data('itemCategory'),
            itemGender: $trigger.data('itemGender') || $card.data('itemGender'),
            itemType: $trigger.data('itemType') || $card.data('itemType'),
            itemAge: $trigger.data('itemAge') || $card.data('itemAge'),
            itemSeller: $trigger.data('itemSeller') || $card.data('itemSeller'),
            itemDetailUrl: $trigger.data('itemDetailUrl') || $card.data('itemDetailUrl')
        };

        renderQuickView({
            id: fallback.itemId,
            name: fallback.itemName,
            priceDisplay: fallback.itemPrice,
            primaryImage: fallback.itemImage,
            secondaryImage: fallback.itemImageSecondary,
            description: fallback.itemDescription,
            category: fallback.itemCategory,
            gender: fallback.itemGender,
            listingType: fallback.itemType,
            itemAgeLabel: fallback.itemAge,
            sellerName: fallback.itemSeller,
            detailUrl: fallback.itemDetailUrl
        }, fallback);

        if (!itemId) {
            updateQuickViewState('Full item details are not available for this product.', true);
            return;
        }

        try {
            updateQuickViewState('Loading item details...', false);
            const response = await fetch('/api/items/' + encodeURIComponent(itemId) + '/quick-view', {
                method: 'GET',
                credentials: 'same-origin'
            });

            if (!response.ok) {
                throw new Error('Quick view request failed');
            }

            const data = await response.json();
            renderQuickView(data, fallback);
        } catch (error) {
            console.error(error);
            updateQuickViewState('', false);
        }
    }

    async function addToCart($trigger) {
        if (!isLoggedIn()) {
            redirectToLogin();
            return;
        }

        const itemId = resolveItemId($trigger);
        const itemName = resolveItemName($trigger);
        if (!itemId) {
            notifyError('This item is not available for cart right now.');
            return;
        }

        try {
            const summary = await requestJson('/account/cart/items/' + encodeURIComponent(itemId), 'POST');
            renderCart(summary);
            notifySuccess(itemName, 'is added to cart!');
        } catch (error) {
            notifyError('Unable to add item to cart.');
        }
    }

    async function removeFromCart($trigger) {
        if (!isLoggedIn()) {
            redirectToLogin();
            return;
        }

        const cartItemId = Number($trigger.data('cartItemId'));
        const itemName = $trigger.data('itemName') || 'Item';
        if (!cartItemId) {
            notifyError('This cart item is not available right now.');
            return;
        }

        try {
            const summary = await requestJson('/account/cart/items/' + encodeURIComponent(cartItemId), 'DELETE');
            renderCart(summary);
            renderCartPage(summary);
            notifySuccess(itemName, 'was removed from cart.');
        } catch (error) {
            notifyError('Unable to remove item from cart.');
        }
    }

    async function removeFromFavorite($trigger) {
        if (!isLoggedIn()) {
            redirectToLogin();
            return;
        }

        const favoriteItemId = Number($trigger.data('favoriteItemId'));
        const itemName = $trigger.data('itemName') || 'Item';
        if (!favoriteItemId) {
            notifyError('This favorite item is not available right now.');
            return;
        }

        try {
            const summary = await requestJson('/account/favorites/items/' + encodeURIComponent(favoriteItemId), 'DELETE');
            renderFavorites(summary);
            notifySuccess(itemName, 'was removed from favorites.');
        } catch (error) {
            notifyError('Unable to remove item from favorites.');
        }
    }

    async function proceedToCheckout($trigger) {
        if (!isLoggedIn()) {
            redirectToLogin();
            return;
        }

        const itemId = resolveItemId($trigger);
        if (!itemId) {
            notifyError('This item is not available for checkout right now.');
            return;
        }

        try {
            const summary = await requestJson('/account/cart/items/' + encodeURIComponent(itemId), 'POST');
            renderCart(summary);
            window.location.href = '/shoping-cart';
        } catch (error) {
            notifyError('Unable to proceed to checkout.');
        }
    }

    async function addToFavorite($trigger) {
        if (!isLoggedIn()) {
            redirectToLogin();
            return;
        }

        const itemId = resolveItemId($trigger);
        const itemName = resolveItemName($trigger);
        if (!itemId) {
            notifyError('This item is not available for favorites right now.');
            return;
        }

        try {
            const summary = await requestJson('/account/favorites/items/' + encodeURIComponent(itemId), 'POST');
            renderFavorites(summary);
            $trigger.addClass('js-addedwish-detail js-addedwish-b2');
            notifySuccess(itemName, 'is added to favorites!');
        } catch (error) {
            notifyError('Unable to add item to favorites.');
        }
    }

    $('.js-addwish-b2, .js-addwish-detail').on('click', function (e) {
        e.preventDefault();
        addToFavorite($(this));
    });

    $('.js-addcart-detail').on('click', function (e) {
        e.preventDefault();
        addToCart($(this));
    });

    $('.js-proceed-checkout').on('click', function (e) {
        e.preventDefault();
        proceedToCheckout($(this));
    });

    $(document).on('click', '.js-remove-cart-item', function (e) {
        e.preventDefault();
        removeFromCart($(this));
    });

    $(document).on('click', '.js-remove-favorite-item', function (e) {
        e.preventDefault();
        removeFromFavorite($(this));
    });

    if (isLoggedIn()) {
        loadCartSummary();
        loadFavoriteSummary();
    } else {
        setCount('.js-cart-count', 0);
        setCount('.js-favorite-count', 0);
    }



})(jQuery);
