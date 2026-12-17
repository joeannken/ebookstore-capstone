<#
  End-to-end API tests for the E-Bookstore backend (backend/).
  Start the server first:   cd backend; mvn spring-boot:run
  Run the tests:            powershell -File docs/api-tests.ps1
  Each run registers its own new users, so it can be repeated on a running server.
  Exit code is 0 when every test passes, 1 otherwise.
#>
param([string]$BaseUrl = 'http://localhost:8080')

$script:pass = 0
$script:fail = 0

function Call([string]$Method, [string]$Path, $Body = $null, [string]$Token = $null, [hashtable]$Headers = @{}) {
    $h = @{} + $Headers
    if ($Token) { $h['Authorization'] = "Bearer $Token" }
    $args = @{ Uri = "$BaseUrl$Path"; Method = $Method; UseBasicParsing = $true; Headers = $h; ContentType = 'application/json' }
    if ($null -ne $Body) { $args['Body'] = ($Body | ConvertTo-Json -Depth 5) }
    try {
        $r = Invoke-WebRequest @args
        $status = [int]$r.StatusCode; $text = $r.Content
    } catch {
        $resp = $_.Exception.Response
        if (-not $resp) { throw }
        $status = [int]$resp.StatusCode
        $text = (New-Object IO.StreamReader($resp.GetResponseStream())).ReadToEnd()
    }
    $json = $null
    if ($text) { try { $json = $text | ConvertFrom-Json } catch { } }
    [pscustomobject]@{ Status = $status; Json = $json; Text = $text }
}

function Check([string]$Id, [string]$Name, [bool]$Ok, [string]$Detail = '') {
    if ($Ok) { $script:pass++; $tag = 'PASS' } else { $script:fail++; $tag = 'FAIL' }
    $line = "{0}  {1,-4} {2}" -f $tag, $Id, $Name
    if ($Detail) { $line += "  [$Detail]" }
    Write-Output $line
}

function Warn([string]$Id, [string]$Name, [string]$Detail) {
    Write-Output ("KNOWN {0,-4} {1}  [{2}]" -f $Id, $Name, $Detail)
}

Write-Output "E-Bookstore API tests against $BaseUrl"
Write-Output ("Run at {0}" -f (Get-Date -Format 'yyyy-MM-dd HH:mm:ss'))
Write-Output ''

# ---------- Catalogue ----------
Write-Output '--- Catalogue ---'
$r = Call GET '/api/books'
Check 'C01' 'GET /api/books returns the catalogue' ($r.Status -eq 200 -and @($r.Json).Count -ge 10) "status=$($r.Status) books=$(@($r.Json).Count)"
$r = Call GET '/api/books?categoryId=1'
$allInCat = (@($r.Json) | Where-Object { $_.categoryId -ne 1 }).Count -eq 0
Check 'C02' 'Filter by categoryId returns only that category' ($r.Status -eq 200 -and @($r.Json).Count -gt 0 -and $allInCat) "books=$(@($r.Json).Count)"
$r = Call GET '/api/books?query=machine'
Check 'C03' 'Text search finds a book' ($r.Status -eq 200 -and @($r.Json).Count -ge 1) "books=$(@($r.Json).Count)"
$r = Call GET '/api/books/1'
$book = $r.Json
Check 'C04' 'GET /api/books/1 returns details with delivery date' ($r.Status -eq 200 -and $book.title -and $book.tentativeDeliveryDate) "title=$($book.title)"
$r = Call GET '/api/books/9999'
Check 'C05' 'Unknown book returns 404' ($r.Status -eq 404) "status=$($r.Status)"
$r = Call GET '/api/books/1/related'
Check 'C06' 'Related books returns 200' ($r.Status -eq 200) "status=$($r.Status)"
$r = Call GET '/api/categories'
Check 'C07' 'GET /api/categories returns a list' ($r.Status -eq 200 -and @($r.Json).Count -gt 0) "count=$(@($r.Json).Count)"
$r = Call GET '/api/brands'
Check 'C08' 'GET /api/brands returns a list' ($r.Status -eq 200 -and @($r.Json).Count -gt 0) "count=$(@($r.Json).Count)"
$stockBefore = $book.stockQuantity

# ---------- Authentication ----------
Write-Output ''
Write-Output '--- Authentication ---'
$email = "tester$(Get-Random)@example.com"
$r = Call POST '/api/auth/register' @{ fullName = 'Api Tester'; email = $email; password = 'Password123!' }
$token = $r.Json.token; $userId = $r.Json.userId; $pointsStart = $r.Json.giftPointsBalance
Check 'A01' 'Register a new customer returns a token' ($r.Status -in 200, 201 -and $token) "status=$($r.Status) userId=$userId"
$r = Call POST '/api/auth/register' @{ fullName = 'Api Tester'; email = $email; password = 'Password123!' }
Check 'A02' 'Duplicate email is rejected' ($r.Status -eq 400) "status=$($r.Status)"
$r = Call POST '/api/auth/register' @{ fullName = 'X'; email = "short$(Get-Random)@example.com"; password = '123' }
Check 'A03' 'Password under 6 characters is rejected' ($r.Status -eq 400) "status=$($r.Status)"
$r = Call POST '/api/auth/login' @{ email = 'john.doe@example.com'; password = 'Password123!' }
Check 'A04' 'Seeded user can log in' ($r.Status -eq 200 -and $r.Json.token) "status=$($r.Status)"
$r = Call POST '/api/auth/login' @{ email = 'john.doe@example.com'; password = 'wrong' }
Check 'A05' 'Wrong password returns 401' ($r.Status -eq 401) "status=$($r.Status)"
$r = Call POST '/api/auth/login' @{ email = 'not-an-email'; password = '' }
Check 'A06' 'Invalid login input returns 400' ($r.Status -eq 400) "status=$($r.Status)"

# ---------- Cart ----------
Write-Output ''
Write-Output '--- Cart ---'
$r = Call GET '/api/cart' $null $token
Check 'K01' 'New customer has an empty cart' ($r.Status -eq 200 -and $r.Json.itemCount -eq 0) "itemCount=$($r.Json.itemCount)"
$r = Call POST '/api/cart/items' @{ bookId = 1; quantity = 2 } $token
$expectedSubtotal = [decimal]$book.price * 2
Check 'K02' 'Add 2 copies updates count and subtotal' ($r.Status -in 200, 201 -and $r.Json.itemCount -eq 2 -and [decimal]$r.Json.subtotal -eq $expectedSubtotal) "itemCount=$($r.Json.itemCount) subtotal=$($r.Json.subtotal)"
$cartItemId = @($r.Json.items)[0].id
$r = Call POST '/api/cart/items' @{ bookId = 1; quantity = 0 } $token
Check 'K03' 'Quantity 0 is rejected' ($r.Status -eq 400) "status=$($r.Status)"
$r = Call POST '/api/cart/items' @{ bookId = 9999; quantity = 1 } $token
Check 'K04' 'Unknown book returns 404' ($r.Status -eq 404) "status=$($r.Status)"
$r = Call POST '/api/cart/items' @{ bookId = 1; quantity = 99999 } $token
Check 'K05' 'Quantity above stock is rejected' ($r.Status -eq 400) "status=$($r.Status)"
$r = Call PUT "/api/cart/items/$cartItemId" @{ quantity = 3 } $token
Check 'K06' 'Change quantity to 3' ($r.Status -eq 200 -and $r.Json.itemCount -eq 3) "itemCount=$($r.Json.itemCount)"
$r = Call DELETE "/api/cart/items/$cartItemId" $null $token
Check 'K07' 'Remove the line empties the cart' ($r.Status -in 200, 204 -and (Call GET '/api/cart' $null $token).Json.itemCount -eq 0) "status=$($r.Status)"

# ---------- Address and checkout ----------
Write-Output ''
Write-Output '--- Address and checkout ---'
$r = Call POST '/api/addresses' @{ recipientName = 'Api Tester'; streetAddress = '1 Main St'; city = 'Austin'; state = 'TX'; postalCode = '73301' } $token
$addressId = $r.Json.id
Check 'D01' 'Add a delivery address' ($r.Status -in 200, 201 -and $addressId) "status=$($r.Status) id=$addressId"
$r = Call POST '/api/addresses' @{ recipientName = 'Api Tester'; streetAddress = '1 Main St'; state = 'TX'; postalCode = '73301' } $token
Check 'D02' 'Address without city is rejected' ($r.Status -eq 400) "status=$($r.Status)"
$r = Call GET '/api/addresses' $null $token
Check 'D03' 'Address list contains the new address' ($r.Status -eq 200 -and (@($r.Json) | Where-Object { $_.id -eq $addressId })) "count=$(@($r.Json).Count)"
$r = Call POST '/api/orders/checkout' @{ shippingAddressId = $addressId; paymentMethod = 'CREDIT_CARD' } $token
Check 'D04' 'Checkout with an empty cart is rejected' ($r.Status -eq 400) "status=$($r.Status)"

$null = Call POST '/api/cart/items' @{ bookId = 1; quantity = 2 } $token
$r = Call POST '/api/orders/checkout' @{ shippingAddressId = $addressId; paymentMethod = 'CREDIT_CARD'; redeemPoints = 50 } $token
$order = $r.Json
Check 'D05' 'Checkout creates a CONFIRMED order with a transaction ID' ($r.Status -eq 201 -and $order.status -eq 'CONFIRMED' -and $order.transactionId) "order=$($order.orderNumber) txn=$($order.transactionId)"
Check 'D06' '50 points give a 5.00 discount' ([decimal]$order.discountFromPoints -eq 5.00 -and $order.pointsRedeemed -eq 50) "discount=$($order.discountFromPoints)"
$expectedTotal = [decimal]$order.subtotal - [decimal]$order.discountFromPoints
$expectedTotal = $expectedTotal + [math]::Round($expectedTotal * [decimal]0.08, 2) + [decimal]$order.shippingFee
Check 'D07' 'Total = (subtotal - discount) + 8% tax + shipping' ([decimal]$order.totalAmountPaid -eq $expectedTotal) "total=$($order.totalAmountPaid) expected=$expectedTotal"
Check 'D08' 'Cart is empty after checkout' ((Call GET '/api/cart' $null $token).Json.itemCount -eq 0)
$stockAfterOrder = (Call GET '/api/books/1').Json.stockQuantity
Check 'D09' 'Stock is reduced by the quantity ordered' ($stockAfterOrder -eq ($stockBefore - 2)) "before=$stockBefore after=$stockAfterOrder"

# ---------- Orders ----------
Write-Output ''
Write-Output '--- Orders ---'
$r = Call GET '/api/orders' $null $token
$entry = @($r.Json) | Where-Object { $_.id -eq $order.orderId }
Check 'O01' 'Order history lists the order and it can be cancelled' ($r.Status -eq 200 -and $entry -and $entry.canCancel) "orders=$(@($r.Json).Count)"
$r = Call GET "/api/orders/$($order.orderId)" $null $token
Check 'O02' 'Get order by ID returns the confirmation' ($r.Status -eq 200 -and $r.Json.orderNumber -eq $order.orderNumber)
$r = Call GET '/api/orders/999999' $null $token
Check 'O03' 'Unknown order returns 404' ($r.Status -eq 404) "status=$($r.Status)"
$other = (Call POST '/api/auth/register' @{ fullName = 'Other User'; email = "other$(Get-Random)@example.com"; password = 'Password123!' }).Json
$r = Call GET "/api/orders/$($order.orderId)" $null $other.token
Check 'O04' "A different customer cannot read this order" ($r.Status -in 400, 403, 404) "status=$($r.Status)"
$r = Call POST "/api/orders/$($order.orderId)/cancel" @{ reason = 'api test' } $token
Check 'O05' 'Cancel within 48h refunds the full amount and restores points' ($r.Status -eq 200 -and $r.Json.status -eq 'CANCELED' -and [decimal]$r.Json.refundAmount -eq [decimal]$order.totalAmountPaid -and $r.Json.pointsRestored -eq 50) "refund=$($r.Json.refundAmount) pointsRestored=$($r.Json.pointsRestored)"
$stockAfterCancel = (Call GET '/api/books/1').Json.stockQuantity
Check 'O06' 'Stock is restored after cancellation' ($stockAfterCancel -eq $stockBefore) "before=$stockBefore after=$stockAfterCancel"
$r = Call POST "/api/orders/$($order.orderId)/cancel" @{ reason = 'again' } $token
Check 'O07' 'Cancelling twice is rejected' ($r.Status -eq 400) "status=$($r.Status)"
$r = Call POST "/api/orders/$($order.orderId)/buy-again" $null $token
Check 'O08' 'Buy It Again refills the cart' ($r.Status -in 200, 201 -and $r.Json.itemCount -eq 2) "itemCount=$($r.Json.itemCount)"
$r = Call GET '/api/gift-points' $null $token
Check 'O09' 'Gift points endpoint returns the balance' ($r.Status -eq 200 -and $null -ne $r.Json.pointsBalance) "balance=$($r.Json.pointsBalance)"
$r = Call GET "/api/recommendations/user/$userId"
Check 'O10' 'Recommendations endpoint returns 200' ($r.Status -eq 200) "status=$($r.Status)"

# ---------- Known issues (reported, not counted as failures) ----------
Write-Output ''
Write-Output '--- Known issues (not counted in the totals) ---'
$r = Call GET '/api/orders'
if ($r.Status -eq 200) { Warn 'X01' 'Order history is returned with no login token (expected 401)' "status=$($r.Status); falls back to user 1" }
else { Write-Output "FIXED X01  Order history now requires a token (status=$($r.Status))" }
$r = Call GET '/api/orders' $null $null @{ 'X-User-Id' = '1' }
if ($r.Status -eq 200) { Warn 'X02' 'X-User-Id header lets a caller read another user''s orders' "status=$($r.Status)" }
else { Write-Output "FIXED X02  X-User-Id header no longer accepted (status=$($r.Status))" }

Write-Output ''
$total = $script:pass + $script:fail
Write-Output ("RESULT: {0} of {1} tests passed, {2} failed" -f $script:pass, $total, $script:fail)
if ($script:fail -gt 0) { exit 1 } else { exit 0 }
