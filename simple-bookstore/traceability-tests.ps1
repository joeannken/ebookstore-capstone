<#
  Design traceability tests for simple-bookstore.

  Checks that the RUNNING application matches the design documents:
    - DatabaseDesign.md : tables, columns, types, keys, constraints, defaults (read from the live H2 database)
    - ApiDesign.md      : every endpoint, object shape, status code and error format (called over HTTP)

  Read from the Markdown files: columns and types, primary keys, foreign keys, the endpoint list and the JSON object shapes.
  Written in this script (taken from the same documents): the UNIQUE rules, the three CHECK rules and the sample values (298.00, 447.00, 5 books).

  Start the app first:   cd simple-bookstore; java -jar target/bookstore-1.0.0.jar --server.port=8081
  Run:                   powershell -ExecutionPolicy Bypass -File simple-bookstore/traceability-tests.ps1
  Exit code 0 = every check passed.
#>
param(
    [string]$AppUrl = 'http://localhost:8081',
    [string]$Repo = (Split-Path $PSScriptRoot -Parent)
)

$script:pass = 0
$script:fail = 0
$script:hit = @{}
$script:sid = $null

function Check([string]$Id, [string]$Name, [bool]$Ok, [string]$Detail = '') {
    if ($Ok) { $script:pass++; $tag = 'PASS' } else { $script:fail++; $tag = 'FAIL' }
    $line = "{0}  {1,-5} {2}" -f $tag, $Id, $Name
    if ($Detail) { $line += "  [$Detail]" }
    Write-Output $line
}

# ---------------------------------------------------------------- H2 console (live database)
function Open-Db {
    $r = Invoke-WebRequest -UseBasicParsing "$AppUrl/h2-console/"
    $script:sid = [regex]::Match($r.Content, 'jsessionid=([0-9a-f]+)').Groups[1].Value
    $null = Invoke-WebRequest -UseBasicParsing "$AppUrl/h2-console/login.do?jsessionid=$($script:sid)" -Method Post `
        -ContentType 'application/x-www-form-urlencoded' `
        -Body @{ language = 'en'; setting = 'Generic H2 (Embedded)'; name = 'Generic H2 (Embedded)'; driver = 'org.h2.Driver'; url = 'jdbc:h2:mem:bookstoredb'; user = 'sa'; password = '' }
}

function Sql([string]$Statement) {
    $q = Invoke-WebRequest -UseBasicParsing "$AppUrl/h2-console/query.do?jsessionid=$($script:sid)" -Method Post `
        -ContentType 'application/x-www-form-urlencoded' -Body @{ sql = $Statement }
    $html = $q.Content
    if ($html -match 'class="error"') {
        $msg = [regex]::Match($html, '<div class="error">(.*?)</div>', 'Singleline').Groups[1].Value
        $msg = $msg -replace '<br\s*/?>', "`n"
        $msg = [Net.WebUtility]::HtmlDecode(($msg -replace '<[^>]+>', ' ')).Trim()
        $short = ($msg -split "`n")[0].Trim()
        if ($short.Length -gt 110) { $short = $short.Substring(0, 110) + '...' }
        return [pscustomobject]@{ Ok = $false; Error = $short; Rows = @() }
    }
    $rows = New-Object Collections.Generic.List[object]
    $table = [regex]::Match($html, '<table class="resultSet".*?</table>', 'Singleline').Value
    if ($table) {
        $trs = [regex]::Matches($table, '<tr>(.*?)</tr>', 'Singleline')
        for ($i = 1; $i -lt $trs.Count; $i++) {
            $cells = [regex]::Matches($trs[$i].Groups[1].Value, '<td>(.*?)</td>', 'Singleline') | ForEach-Object {
                $v = $_.Groups[1].Value
                if ($v -eq '<i>null</i>') { $null } else { [Net.WebUtility]::HtmlDecode($v) }
            }
            $rows.Add(@($cells))
        }
    }
    return [pscustomobject]@{ Ok = $true; Error = ''; Rows = $rows.ToArray() }
}

function Scalar([string]$Statement) { $r = Sql $Statement; if ($r.Rows.Count) { $r.Rows[0][0] } else { $null } }

# ---------------------------------------------------------------- HTTP (live API)
function Api([string]$Method, [string]$Template, [string]$Path, $Body = $null, [string]$Raw = $null) {
    $script:hit["$Method $Template"] = $true
    $a = @{ Uri = "$AppUrl$Path"; Method = $Method; UseBasicParsing = $true; ContentType = 'application/json' }
    if ($Raw) { $a['Body'] = $Raw } elseif ($null -ne $Body) { $a['Body'] = ($Body | ConvertTo-Json -Depth 6) }
    try { $r = Invoke-WebRequest @a; $status = [int]$r.StatusCode; $text = $r.Content }
    catch {
        $resp = $_.Exception.Response
        if (-not $resp) { throw }
        $status = [int]$resp.StatusCode
        $text = (New-Object IO.StreamReader($resp.GetResponseStream())).ReadToEnd()
    }
    $json = $null
    if ($text) { try { $json = $text | ConvertFrom-Json } catch { } }
    [pscustomobject]@{ Status = $status; Json = $json; Text = $text }
}

function Names($Obj) { if ($null -eq $Obj) { @() } else { @($Obj.PSObject.Properties.Name) | Sort-Object } }
function SameSet($A, $B) { (@($A) -join ',') -eq (@($B) -join ',') }
function DiffSets($Actual, $Expected) {
    $missing = @($Expected | Where-Object { $_ -notin $Actual }); $extra = @($Actual | Where-Object { $_ -notin $Expected })
    $s = ''; if ($missing) { $s += "missing: $($missing -join ',') " }; if ($extra) { $s += "extra: $($extra -join ',')" }; $s.Trim()
}

# ---------------------------------------------------------------- read the design documents
$dbDoc = [IO.File]::ReadAllText((Join-Path $Repo 'DatabaseDesign.md'))
$apiDoc = [IO.File]::ReadAllText((Join-Path $Repo 'ApiDesign.md'))

Write-Output "Design traceability tests against $AppUrl"
Write-Output ("Run at {0}" -f (Get-Date -Format 'yyyy-MM-dd HH:mm:ss'))
Write-Output "Documents: DatabaseDesign.md, ApiDesign.md (expected values are read from them)"
Open-Db

# ================================================================ PART 1: DATABASE vs DatabaseDesign.md
Write-Output ''
Write-Output '=== PART 1: live database vs DatabaseDesign.md ==='

$tableMap = [ordered]@{ Product = 'PRODUCT'; Cart = 'CART'; CartItem = 'CART_ITEM'; Order = 'ORDERS'; Payment = 'PAYMENT' }

$tables = (Sql "SELECT TABLE_NAME FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA='PUBLIC'").Rows | ForEach-Object { $_[0] } | Sort-Object
Check 'T01' 'The database has exactly the 5 documented tables' (SameSet $tables ($tableMap.Values | Sort-Object)) ($tables -join ', ')

$live = @{}
(Sql "SELECT TABLE_NAME, COLUMN_NAME, DATA_TYPE, CHARACTER_MAXIMUM_LENGTH, NUMERIC_PRECISION, NUMERIC_SCALE FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA='PUBLIC'").Rows |
    ForEach-Object { $live["$($_[0]).$($_[1])"] = $_ }

function ExpectedType([string]$t) {
    if ($t -eq 'BIGINT') { return @{ Type = 'BIGINT' } }
    if ($t -eq 'INT') { return @{ Type = 'INTEGER' } }
    if ($t -eq 'TIMESTAMP') { return @{ Type = 'TIMESTAMP' } }
    # H2 reports TEXT as CHARACTER VARYING with a maximum length of 1,000,000,000 (unbounded). A VARCHAR(1000) would not pass.
    if ($t -eq 'TEXT') { return @{ Type = 'CHARACTER VARYING'; Len = '1000000000' } }
    if ($t -match '^VARCHAR\((\d+)\)$') { return @{ Type = 'CHARACTER VARYING'; Len = $Matches[1] } }
    if ($t -match '^DECIMAL\((\d+),\s?(\d+)\)$') { return @{ Type = 'NUMERIC'; Prec = $Matches[1]; Scale = $Matches[2] } }
    return @{ Type = "UNKNOWN($t)" }
}

$n = 1
foreach ($entity in $tableMap.Keys) {
    $tbl = $tableMap[$entity]
    $section = [regex]::Match($dbDoc, "(?ms)^### 2\.\d $entity[^\n]*\n(.*?)(?=^### |^## )").Groups[1].Value
    $docCols = [regex]::Matches($section, '(?m)^\| `(\w+)` \| ([A-Z]+(?:\(\d+(?:,\s?\d+)?\))?) \|') |
        ForEach-Object { [pscustomobject]@{ Name = $_.Groups[1].Value.ToUpper(); Type = $_.Groups[2].Value } }
    $problems = @()
    foreach ($c in $docCols) {
        $row = $live["$tbl.$($c.Name)"]
        if (-not $row) { $problems += "$($c.Name) missing"; continue }
        $e = ExpectedType $c.Type
        if ($row[2] -ne $e.Type) { $problems += "$($c.Name) is $($row[2]), document says $($c.Type)"; continue }
        if ($e.Len -and $row[3] -ne $e.Len) { $problems += "$($c.Name) length $($row[3]), document says $($e.Len)" }
        if ($e.Prec -and ($row[4] -ne $e.Prec -or $row[5] -ne $e.Scale)) { $problems += "$($c.Name) precision $($row[4]),$($row[5]), document says $($e.Prec),$($e.Scale)" }
    }
    $liveNames = $live.Keys | Where-Object { $_ -like "$tbl.*" } | ForEach-Object { $_.Split('.')[1] }
    $extra = @($liveNames | Where-Object { $_ -notin $docCols.Name })
    if ($extra) { $problems += "undocumented columns: $($extra -join ',')" }
    Check ("T0{0}" -f (++$n)) "$entity -> $tbl : $($docCols.Count) documented columns present with matching types" ($problems.Count -eq 0 -and $docCols.Count -gt 0) ($problems -join '; ')
}

# keys and constraints (DatabaseDesign.md section 3)
$pk = (Sql "SELECT tc.TABLE_NAME, LISTAGG(k.COLUMN_NAME, ',') WITHIN GROUP (ORDER BY k.ORDINAL_POSITION) FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS tc JOIN INFORMATION_SCHEMA.KEY_COLUMN_USAGE k ON k.CONSTRAINT_SCHEMA=tc.CONSTRAINT_SCHEMA AND k.CONSTRAINT_NAME=tc.CONSTRAINT_NAME AND k.TABLE_NAME=tc.TABLE_NAME WHERE tc.TABLE_SCHEMA='PUBLIC' AND tc.CONSTRAINT_TYPE='PRIMARY KEY' GROUP BY tc.TABLE_NAME, tc.CONSTRAINT_NAME").Rows | ForEach-Object { "$($_[0]).$($_[1])" } | Sort-Object
$pkDoc = [regex]::Matches([regex]::Match($dbDoc, '(?ms)### Primary keys(.*?)### Foreign keys').Groups[1].Value, '(?m)^\| (\w+) \| `(\w+)` \|') |
    ForEach-Object { "$($tableMap[$_.Groups[1].Value]).$($_.Groups[2].Value.ToUpper())" } | Sort-Object
Check 'K01' 'Primary keys match the 5 documented keys' ((SameSet $pk $pkDoc) -and $pkDoc.Count -eq 5) (DiffSets $pk $pkDoc)

$fk = (Sql "SELECT k.TABLE_NAME, k.COLUMN_NAME, u.TABLE_NAME, rc.DELETE_RULE FROM INFORMATION_SCHEMA.REFERENTIAL_CONSTRAINTS rc JOIN INFORMATION_SCHEMA.KEY_COLUMN_USAGE k ON k.CONSTRAINT_SCHEMA=rc.CONSTRAINT_SCHEMA AND k.CONSTRAINT_NAME=rc.CONSTRAINT_NAME JOIN INFORMATION_SCHEMA.TABLE_CONSTRAINTS u ON u.CONSTRAINT_SCHEMA=rc.UNIQUE_CONSTRAINT_SCHEMA AND u.CONSTRAINT_NAME=rc.UNIQUE_CONSTRAINT_NAME WHERE rc.CONSTRAINT_SCHEMA='PUBLIC'").Rows |
    ForEach-Object { "$($_[0]).$($_[1])->$($_[2]) $($_[3])" } | Sort-Object
$fkDoc = [regex]::Matches([regex]::Match($dbDoc, '(?ms)### Foreign keys(.*?)### Other constraints').Groups[1].Value,
    '(?m)^\| (\w+) \| `(\w+)` \| (\w+)\(`\w+`\) \| (CASCADE|RESTRICT)') |
    ForEach-Object { "$($tableMap[$_.Groups[1].Value]).$($_.Groups[2].Value.ToUpper())->$($tableMap[$_.Groups[3].Value]) $($_.Groups[4].Value)" } | Sort-Object
Check 'K02' 'Foreign keys and ON DELETE rules match the 4 documented ones' ((SameSet $fk $fkDoc) -and $fkDoc.Count -eq 4) (DiffSets $fk $fkDoc)

$uq = (Sql "SELECT tc.TABLE_NAME, LISTAGG(k.COLUMN_NAME, ',') WITHIN GROUP (ORDER BY k.ORDINAL_POSITION) FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS tc JOIN INFORMATION_SCHEMA.KEY_COLUMN_USAGE k ON k.CONSTRAINT_SCHEMA=tc.CONSTRAINT_SCHEMA AND k.CONSTRAINT_NAME=tc.CONSTRAINT_NAME AND k.TABLE_NAME=tc.TABLE_NAME WHERE tc.TABLE_SCHEMA='PUBLIC' AND tc.CONSTRAINT_TYPE='UNIQUE' GROUP BY tc.TABLE_NAME, tc.CONSTRAINT_NAME").Rows | ForEach-Object { "$($_[0]).$($_[1])" } | Sort-Object
$uqDoc = @('PRODUCT.ISBN', 'CART_ITEM.CART_ID,PRODUCT_ID', 'ORDERS.CART_ID', 'ORDERS.ORDER_NUMBER', 'PAYMENT.ORDER_ID') | Sort-Object
Check 'K03' 'UNIQUE constraints match section 3 (isbn; cart+product; order cart; order number; payment order)' (SameSet $uq $uqDoc) (DiffSets $uq $uqDoc)

$ck = (Sql "SELECT tc.TABLE_NAME, cc.CHECK_CLAUSE FROM INFORMATION_SCHEMA.CHECK_CONSTRAINTS cc JOIN INFORMATION_SCHEMA.TABLE_CONSTRAINTS tc ON tc.CONSTRAINT_SCHEMA=cc.CONSTRAINT_SCHEMA AND tc.CONSTRAINT_NAME=cc.CONSTRAINT_NAME WHERE tc.TABLE_SCHEMA='PUBLIC'").Rows | ForEach-Object { "$($_[0]): $($_[1])" }
$hasPrice = [bool]($ck | Where-Object { $_ -match 'PRODUCT: .*PRICE.*>=.*0' })
$hasStock = [bool]($ck | Where-Object { $_ -match 'PRODUCT: .*STOCK_QUANTITY.*>=.*0' })
$hasQty = [bool]($ck | Where-Object { $_ -match 'CART_ITEM: .*QUANTITY.*>=.*1' })
Check 'K04' 'CHECK constraints exist: price >= 0, stock_quantity >= 0, quantity >= 1' ($hasPrice -and $hasStock -and $hasQty) ("found $(@($ck).Count) check constraint(s)")

# behaviour of constraints and defaults (what the database really does)
Write-Output ''
Write-Output '--- constraint and default behaviour (temporary rows, removed afterwards) ---'
$null = Sql "INSERT INTO CART DEFAULT VALUES"
$cart1 = [string](Scalar "SELECT MAX(CART_ID) FROM CART")
$d = (Sql "SELECT STATUS, CREATED_AT FROM CART WHERE CART_ID=$cart1").Rows[0]
Check 'D01' 'Cart defaults: status = ACTIVE and created_at is set' ($d[0] -eq 'ACTIVE' -and $d[1]) "status=$($d[0])"

$null = Sql "INSERT INTO PRODUCT (TITLE, AUTHOR, PRICE) VALUES ('Trace temp', 'Trace', 1.00)"
$tmpProd = [string](Scalar "SELECT MAX(PRODUCT_ID) FROM PRODUCT")
Check 'D02' 'Product default: stock_quantity = 0' ((Scalar "SELECT STOCK_QUANTITY FROM PRODUCT WHERE PRODUCT_ID=$tmpProd") -eq '0')

# A statement only counts as "rejected" when the database refuses it for the expected reason.
function RejectedFor($r, [string]$Pattern) { (-not $r.Ok) -and ($r.Error -match $Pattern) }

$r = Sql "INSERT INTO PRODUCT (TITLE, AUTHOR, PRICE, STOCK_QUANTITY) VALUES ('Bad', 'Bad', -1.00, 1)"
Check 'D03' 'Negative price is rejected by the database (CHECK)' (RejectedFor $r 'Check constraint|CONSTRAINT_') $r.Error
$r = Sql "INSERT INTO PRODUCT (TITLE, AUTHOR, PRICE, STOCK_QUANTITY) VALUES ('Bad', 'Bad', 1.00, -1)"
Check 'D04' 'Negative stock is rejected by the database (CHECK)' (RejectedFor $r 'Check constraint|CONSTRAINT_') $r.Error
$r = Sql "INSERT INTO PRODUCT (TITLE, AUTHOR, ISBN, PRICE) VALUES ('Dup', 'Dup', '978-0000000001', 1.00)"
Check 'D05' 'Duplicate ISBN is rejected (UNIQUE)' (RejectedFor $r 'Unique index|primary key violation') $r.Error
$r = Sql "INSERT INTO PRODUCT (AUTHOR, PRICE) VALUES ('NoTitle', 1.00)"
Check 'D06' 'Product without a title is rejected (NOT NULL on TITLE)' (RejectedFor $r 'NULL not allowed for column "TITLE"') $r.Error

$r = Sql "INSERT INTO CART_ITEM (CART_ID, PRODUCT_ID, QUANTITY, UNIT_PRICE) VALUES ($cart1, $tmpProd, 0, 1.00)"
Check 'D07' 'Cart item with quantity 0 is rejected (CHECK)' (RejectedFor $r 'Check constraint|CONSTRAINT_') $r.Error
$r = Sql "INSERT INTO CART_ITEM (CART_ID, PRODUCT_ID, QUANTITY, UNIT_PRICE) VALUES ($cart1, $tmpProd, 1, 1.00)"
$r2 = Sql "INSERT INTO CART_ITEM (CART_ID, PRODUCT_ID, QUANTITY, UNIT_PRICE) VALUES ($cart1, $tmpProd, 1, 1.00)"
Check 'D08' 'The same book cannot appear twice in one cart (UNIQUE cart+product)' ($r.Ok -and (RejectedFor $r2 'Unique index|primary key violation')) $r2.Error
$r = Sql "DELETE FROM PRODUCT WHERE PRODUCT_ID=$tmpProd"
Check 'D09' 'A product that is in a cart cannot be deleted (RESTRICT)' (RejectedFor $r 'Referential integrity') $r.Error

$null = Sql "INSERT INTO ORDERS (CART_ID, ORDER_NUMBER, TOTAL_AMOUNT, RECIPIENT_NAME, STREET_ADDRESS, CITY, STATE, POSTAL_CODE) VALUES ($cart1, 'TRACE-1', 1.00, 'a', 'b', 'c', 'd', 'e')"
$o = (Sql "SELECT ORDER_ID, STATUS, ORDER_DATE FROM ORDERS WHERE ORDER_NUMBER='TRACE-1'").Rows[0]
Check 'D10' 'Order defaults: status = PENDING and order_date is set' ($o[1] -eq 'PENDING' -and $o[2]) "status=$($o[1])"
$r = Sql "INSERT INTO ORDERS (CART_ID, ORDER_NUMBER, TOTAL_AMOUNT, RECIPIENT_NAME, STREET_ADDRESS, CITY, STATE, POSTAL_CODE) VALUES ($cart1, 'TRACE-2', 1.00, 'a', 'b', 'c', 'd', 'e')"
Check 'D11' 'A second order for the same cart is rejected (UNIQUE cart_id)' (RejectedFor $r 'Unique index|primary key violation') $r.Error
$null = Sql "INSERT INTO CART DEFAULT VALUES"
$cart2 = [string](Scalar "SELECT MAX(CART_ID) FROM CART")
$r = Sql "INSERT INTO ORDERS (CART_ID, ORDER_NUMBER, TOTAL_AMOUNT, RECIPIENT_NAME, STREET_ADDRESS, CITY, STATE, POSTAL_CODE) VALUES ($cart2, 'TRACE-1', 1.00, 'a', 'b', 'c', 'd', 'e')"
Check 'D12' 'A duplicate order number is rejected (UNIQUE order_number)' (RejectedFor $r 'Unique index|primary key violation') $r.Error

$orderId = [string]$o[0]
$null = Sql "INSERT INTO PAYMENT (ORDER_ID, PAYMENT_METHOD, AMOUNT, STATUS) VALUES ($orderId, 'CREDIT_CARD', 1.00, 'SUCCESS')"
$p = (Sql "SELECT PAYMENT_DATE FROM PAYMENT WHERE ORDER_ID=$orderId").Rows[0]
Check 'D13' 'Payment default: payment_date is set' ([bool]$p[0])
$r = Sql "INSERT INTO PAYMENT (ORDER_ID, PAYMENT_METHOD, AMOUNT, STATUS) VALUES ($orderId, 'DEBIT_CARD', 1.00, 'SUCCESS')"
Check 'D14' 'A second payment for the same order is rejected (UNIQUE order_id)' (RejectedFor $r 'Unique index|primary key violation') $r.Error
$r = Sql "DELETE FROM CART WHERE CART_ID=$cart1"
Check 'D15' 'A cart that has an order cannot be deleted (RESTRICT)' (RejectedFor $r 'Referential integrity') $r.Error

$null = Sql "DELETE FROM PAYMENT WHERE ORDER_ID=$orderId"
$null = Sql "DELETE FROM ORDERS WHERE ORDER_ID=$orderId"
$itemsBefore = Scalar "SELECT COUNT(*) FROM CART_ITEM WHERE CART_ID=$cart1"
$null = Sql "DELETE FROM CART WHERE CART_ID=$cart1"
$itemsAfter = Scalar "SELECT COUNT(*) FROM CART_ITEM WHERE CART_ID=$cart1"
Check 'D16' 'Deleting a cart deletes its items (CASCADE)' ($itemsBefore -eq '1' -and $itemsAfter -eq '0') "items before=$itemsBefore after=$itemsAfter"
$null = Sql "DELETE FROM CART WHERE CART_ID=$cart2"
$null = Sql "DELETE FROM PRODUCT WHERE PRODUCT_ID=$tmpProd"

# ================================================================ PART 2: API vs ApiDesign.md
Write-Output ''
Write-Output '=== PART 2: live API vs ApiDesign.md ==='

# object shapes (ApiDesign.md section 1)
$shape = @{}
[regex]::Matches([regex]::Match($apiDoc, '(?ms)## 1\. Object shapes(.*?)\n---').Groups[1].Value, '(?m)^\| \*\*(\w+)\*\* \| (.+) \|\s*$') | ForEach-Object {
    $shape[$_.Groups[1].Value] = @([regex]::Matches($_.Groups[2].Value, '`(\w+)`') | ForEach-Object { $_.Groups[1].Value } | Where-Object { $_ -ne 'null' } | Sort-Object -Unique)
}
Check 'S00' "Object shapes read from ApiDesign.md: $($shape.Keys.Count) (Product, CartItem, Cart, Address, Payment, Order, Error)" ($shape.Keys.Count -eq 7)

# endpoints (ApiDesign.md sections 2 to 6)
$docEndpoints = [regex]::Matches($apiDoc, '(?m)^\| (GET|POST|PUT|DELETE) \| `([^`]+)` \|') | ForEach-Object { "$($_.Groups[1].Value) $($_.Groups[2].Value)" }
Check 'S01' "ApiDesign.md lists 11 endpoints" (@($docEndpoints).Count -eq 11) (@($docEndpoints).Count)

function ShapeCheck([string]$Id, [string]$Name, $Obj, [string]$Entity) {
    $act = Names $Obj
    Check $Id "$Name has exactly the documented $Entity fields" (SameSet $act $shape[$Entity]) (DiffSets $act $shape[$Entity])
}
function IsError($r, [int]$code) { $r.Status -eq $code -and (SameSet (Names $r.Json) $shape['Error']) -and $r.Json.status -eq $code }

Write-Output ''
Write-Output '--- Product catalog ---'
$r = Api GET '/api/products' '/api/products'
$books = @($r.Json)
Check 'P01' 'GET /api/products returns the 5 sample books' ($r.Status -eq 200 -and $books.Count -eq 5) "status=$($r.Status) books=$($books.Count)"
ShapeCheck 'P02' 'Product in the list' $books[0] 'Product'
$r = Api GET '/api/products' '/api/products?category=Self%20Help'
$a = @($r.Json); Check 'P03' 'Filter ?category=Self Help returns 2 books' ($a.Count -eq 2) "books=$($a.Count)"
$r = Api GET '/api/products' '/api/products?brand=Nova%20Press'
$a = @($r.Json); Check 'P04' 'Filter ?brand=Nova Press returns 2 books' ($a.Count -eq 2) "books=$($a.Count)"
$r = Api GET '/api/products' '/api/products?q=focus'
$a = @($r.Json); Check 'P05' 'Search ?q=focus returns 1 book' ($a.Count -eq 1) "books=$($a.Count)"
$r = Api GET '/api/products/filters' '/api/products/filters'
Check 'P06' 'GET /api/products/filters returns categories and brands' ($r.Status -eq 200 -and (SameSet (Names $r.Json) @('brands', 'categories')) -and @($r.Json.categories).Count -gt 0 -and @($r.Json.brands).Count -gt 0) "categories=$(@($r.Json.categories).Count) brands=$(@($r.Json.brands).Count)"
$r = Api GET '/api/products/{productId}' '/api/products/1'
Check 'P07' 'GET /api/products/1 returns the book' ($r.Status -eq 200 -and $r.Json.productId -eq 1) $r.Json.title
ShapeCheck 'P08' 'Product details' $r.Json 'Product'
$stockBefore = [int]$r.Json.stockQuantity
$r = Api GET '/api/products/{productId}' '/api/products/999'
Check 'P09' 'Unknown product returns 404 in the documented Error format' (IsError $r 404) $r.Text

Write-Output ''
Write-Output '--- Shopping cart ---'
$r = Api POST '/api/carts' '/api/carts'
$cartId = $r.Json.cartId
Check 'C01' 'POST /api/carts creates an empty ACTIVE cart (201)' ($r.Status -eq 201 -and $r.Json.status -eq 'ACTIVE' -and @($r.Json.items).Count -eq 0 -and [decimal]$r.Json.totalAmount -eq 0) "cartId=$cartId"
ShapeCheck 'C02' 'Cart' $r.Json 'Cart'
$r = Api GET '/api/carts/{cartId}' "/api/carts/$cartId"
Check 'C03' 'GET /api/carts/{cartId} returns the cart' ($r.Status -eq 200 -and $r.Json.cartId -eq $cartId)
$r = Api GET '/api/carts/{cartId}' '/api/carts/999999'
Check 'C04' 'Unknown cart returns 404 in the Error format' (IsError $r 404) $r.Text
$r = Api POST '/api/carts/{cartId}/items' "/api/carts/$cartId/items" @{ productId = 1; quantity = 2 }
Check 'C05' 'Add 2 copies of book 1: total 298.00 (2 x 149.00)' ($r.Status -eq 200 -and [decimal]$r.Json.totalAmount -eq 298.00) "total=$($r.Json.totalAmount)"
ShapeCheck 'C06' 'Cart line' @($r.Json.items)[0] 'CartItem'
$itemId = @($r.Json.items)[0].cartItemId
$r = Api POST '/api/carts/{cartId}/items' "/api/carts/$cartId/items" @{ productId = 1; quantity = 1 }
Check 'C07' 'Adding the same book again raises the quantity to 3 on one line (447.00)' ($r.Status -eq 200 -and @($r.Json.items).Count -eq 1 -and @($r.Json.items)[0].quantity -eq 3 -and [decimal]$r.Json.totalAmount -eq 447.00) "lines=$(@($r.Json.items).Count) total=$($r.Json.totalAmount)"
$r = Api POST '/api/carts/{cartId}/items' "/api/carts/$cartId/items" @{ productId = 4; quantity = 2 }
Check 'C08' 'Asking for more than the stock returns 409' (IsError $r 409) $r.Json.message
$r = Api POST '/api/carts/{cartId}/items' "/api/carts/$cartId/items" @{ productId = 1; quantity = 0 }
Check 'C09' 'Quantity 0 returns 400 in the Error format' (IsError $r 400) $r.Json.message
$r = Api POST '/api/carts/{cartId}/items' "/api/carts/$cartId/items" @{ productId = 999; quantity = 1 }
Check 'C10' 'Unknown product returns 404' (IsError $r 404) $r.Json.message
$r = Api PUT '/api/carts/{cartId}/items/{cartItemId}' "/api/carts/$cartId/items/$itemId" @{ quantity = 1 }
Check 'C11' 'PUT quantity 1 recalculates the total to 149.00' ($r.Status -eq 200 -and [decimal]$r.Json.totalAmount -eq 149.00) "total=$($r.Json.totalAmount)"
$r = Api PUT '/api/carts/{cartId}/items/{cartItemId}' "/api/carts/$cartId/items/$itemId" @{ quantity = 0 }
Check 'C12' 'PUT quantity 0 returns 400' (IsError $r 400) $r.Json.message
$r = Api PUT '/api/carts/{cartId}/items/{cartItemId}' "/api/carts/$cartId/items/999999" @{ quantity = 1 }
Check 'C13' 'PUT on an unknown item returns 404' (IsError $r 404) $r.Json.message
$r = Api DELETE '/api/carts/{cartId}/items/{cartItemId}' "/api/carts/$cartId/items/$itemId"
Check 'C14' 'DELETE removes the line and returns the empty cart' ($r.Status -eq 200 -and @($r.Json.items).Count -eq 0) "lines=$(@($r.Json.items).Count)"
$r = Api DELETE '/api/carts/{cartId}/items/{cartItemId}' "/api/carts/$cartId/items/999999"
Check 'C15' 'DELETE on an unknown item returns 404' (IsError $r 404) $r.Json.message

Write-Output ''
Write-Output '--- Checkout ---'
$addr = @{ recipientName = 'Asha Rao'; streetAddress = '12 MG Road'; city = 'Bengaluru'; state = 'Karnataka'; postalCode = '560001'; phone = '9876543210' }
$r = Api POST '/api/orders' '/api/orders' @{ cartId = $cartId; shippingAddress = $addr }
Check 'O01' 'Checkout with an empty cart returns 400' (IsError $r 400) $r.Json.message
$null = Api POST '/api/carts/{cartId}/items' "/api/carts/$cartId/items" @{ productId = 1; quantity = 2 }
$bad = @{} + $addr; $bad.Remove('city')
$r = Api POST '/api/orders' '/api/orders' @{ cartId = $cartId; shippingAddress = $bad }
Check 'O02' 'Checkout without a city returns 400' (IsError $r 400) $r.Json.message
$r = Api POST '/api/orders' '/api/orders' @{ cartId = 999999; shippingAddress = $addr }
Check 'O03' 'Checkout for an unknown cart returns 404' (IsError $r 404) $r.Json.message
$r = Api POST '/api/orders' '/api/orders' @{ cartId = $cartId; shippingAddress = $addr }
$order = $r.Json; $orderId = $order.orderId
Check 'O04' 'Valid checkout returns 201, status PENDING, payment null, total 298.00' ($r.Status -eq 201 -and $order.status -eq 'PENDING' -and $null -eq $order.payment -and [decimal]$order.totalAmount -eq 298.00) "order=$($order.orderNumber) status=$($order.status)"
Check 'O05' 'Order number looks like ORD-2026-00001' ($order.orderNumber -match '^ORD-\d{4}-\d{5}$') $order.orderNumber
ShapeCheck 'O06' 'Order' $order 'Order'
ShapeCheck 'O07' 'Shipping address' $order.shippingAddress 'Address'
$r = Api POST '/api/orders' '/api/orders' @{ cartId = $cartId; shippingAddress = $addr }
Check 'O08' 'A second checkout for the same cart returns 409' (IsError $r 409) $r.Json.message

Write-Output ''
Write-Output '--- Payment ---'
$card = @{ paymentMethod = 'CREDIT_CARD'; cardHolderName = 'Asha Rao'; cardNumber = '4111111111111111'; expiry = '12/28'; cvv = '123' }
$p = @{} + $card; $p.paymentMethod = 'UPI'
$r = Api POST '/api/orders/{orderId}/payment' "/api/orders/$orderId/payment" $p
Check 'Y01' 'Payment method UPI returns 400' (IsError $r 400) $r.Json.message
$p = @{} + $card; $p.cvv = 'ab'
$r = Api POST '/api/orders/{orderId}/payment' "/api/orders/$orderId/payment" $p
Check 'Y02' 'Invalid CVV returns 400' (IsError $r 400) $r.Json.message
$p = @{} + $card; $p.Remove('cardNumber')
$r = Api POST '/api/orders/{orderId}/payment' "/api/orders/$orderId/payment" $p
Check 'Y03' 'Missing card number returns 400 (not a server error)' (IsError $r 400) "status=$($r.Status) $($r.Text)"
$p = @{} + $card; $p.Remove('paymentMethod')
$r = Api POST '/api/orders/{orderId}/payment' "/api/orders/$orderId/payment" $p
Check 'Y04' 'Missing payment method returns 400 (not a server error)' (IsError $r 400) "status=$($r.Status) $($r.Text)"
$r = Api POST '/api/orders/{orderId}/payment' "/api/orders/$orderId/payment" -Raw '{ this is not json'
Check 'Y05' 'Malformed JSON returns 400' ($r.Status -eq 400) "status=$($r.Status)"
$p = @{} + $card; $p.cardNumber = '4111111111110000'
$r = Api POST '/api/orders/{orderId}/payment' "/api/orders/$orderId/payment" $p
Check 'Y06' 'A declined card (ending 0000) returns 402 "Payment declined"' ((IsError $r 402) -and $r.Json.message -eq 'Payment declined') $r.Json.message
$r = Api GET '/api/orders/{orderId}' "/api/orders/$orderId"
Check 'Y07' 'After a decline the order is still PENDING with no payment (so it can be retried)' ($r.Json.status -eq 'PENDING' -and $null -eq $r.Json.payment)
Check 'Y08' 'No payment row was saved for the declined attempt (database)' ((Scalar "SELECT COUNT(*) FROM PAYMENT WHERE ORDER_ID=$orderId") -eq '0')
$r = Api POST '/api/orders/{orderId}/payment' "/api/orders/$orderId/payment" $card
Check 'Y09' 'Retry with a good card returns 201, order CONFIRMED, payment SUCCESS' ($r.Status -eq 201 -and $r.Json.status -eq 'CONFIRMED' -and $r.Json.payment.status -eq 'SUCCESS' -and $r.Json.payment.transactionId) "txn=$($r.Json.payment.transactionId)"
ShapeCheck 'Y10' 'Payment' $r.Json.payment 'Payment'
Check 'Y11' 'Payment amount equals the order total (298.00)' ([decimal]$r.Json.payment.amount -eq [decimal]$r.Json.totalAmount -and [decimal]$r.Json.payment.amount -eq 298.00) "amount=$($r.Json.payment.amount)"
$r = Api POST '/api/orders/{orderId}/payment' "/api/orders/$orderId/payment" $card
Check 'Y12' 'Paying twice returns 409' (IsError $r 409) $r.Json.message
$r = Api POST '/api/orders/{orderId}/payment' '/api/orders/999999/payment' $card
Check 'Y13' 'Paying for an unknown order returns 404' (IsError $r 404) $r.Json.message

Write-Output ''
Write-Output '--- Confirmation and after-effects ---'
$r = Api GET '/api/orders/{orderId}' "/api/orders/$orderId"
Check 'F01' 'GET /api/orders/{orderId} returns the CONFIRMED order with items, address and payment' ($r.Status -eq 200 -and $r.Json.status -eq 'CONFIRMED' -and @($r.Json.items).Count -eq 1 -and $r.Json.shippingAddress.city -eq 'Bengaluru' -and $r.Json.payment.status -eq 'SUCCESS')
$r = Api GET '/api/orders/{orderId}' '/api/orders/999999'
Check 'F02' 'Unknown order returns 404' (IsError $r 404) $r.Json.message
$r = Api GET '/api/products/{productId}' '/api/products/1'
Check 'F03' 'Stock of book 1 fell by 2 after payment' ([int]$r.Json.stockQuantity -eq $stockBefore - 2) "before=$stockBefore after=$($r.Json.stockQuantity)"
$r = Api GET '/api/carts/{cartId}' "/api/carts/$cartId"
Check 'F04' 'The cart is now CHECKED_OUT' ($r.Json.status -eq 'CHECKED_OUT') $r.Json.status
$r = Api POST '/api/carts/{cartId}/items' "/api/carts/$cartId/items" @{ productId = 1; quantity = 1 }
Check 'F05' 'Adding to a checked-out cart returns 409' (IsError $r 409) $r.Json.message
$cardCols = (Sql "SELECT TABLE_NAME, COLUMN_NAME FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA='PUBLIC' AND (COLUMN_NAME LIKE '%CARD%' OR COLUMN_NAME LIKE '%CVV%' OR COLUMN_NAME LIKE '%EXPIRY%')").Rows
Check 'F06' 'No table has a card number, expiry or CVV column (card details are never stored)' (@($cardCols).Count -eq 0) "columns found: $(@($cardCols).Count)"

# ---------------------------------------------------------------- coverage of the documented endpoints
Write-Output ''
Write-Output '--- Endpoint coverage: every endpoint in ApiDesign.md was called ---'
$missed = @()
foreach ($e in $docEndpoints) {
    if ($script:hit.ContainsKey($e)) { Write-Output ("  called   {0}" -f $e) } else { Write-Output ("  MISSED   {0}" -f $e); $missed += $e }
}
Check 'E01' "All $(@($docEndpoints).Count) documented endpoints were exercised" ($missed.Count -eq 0 -and @($docEndpoints).Count -eq 11) ($missed -join '; ')
$undocumented = @($script:hit.Keys | Where-Object { $_ -notin $docEndpoints })
Check 'E02' 'No call used an endpoint that is not in ApiDesign.md' ($undocumented.Count -eq 0) ($undocumented -join '; ')

$null = Invoke-WebRequest -UseBasicParsing "$AppUrl/h2-console/logout.do?jsessionid=$($script:sid)" -ErrorAction SilentlyContinue
Write-Output ''
$total = $script:pass + $script:fail
Write-Output ("RESULT: {0} of {1} checks passed, {2} failed" -f $script:pass, $total, $script:fail)
if ($script:fail -gt 0) { exit 1 } else { exit 0 }
