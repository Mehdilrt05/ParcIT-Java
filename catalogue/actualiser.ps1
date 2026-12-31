$categories=[ordered]@{monitor='Écran';keyboard='Clavier';mouse='Souris';'external-hard-drive'='Disque externe';headphones='Casque'}
$rows=foreach($key in $categories.Keys){
 $web="https://raw.githubusercontent.com/docyx/pc-part-dataset/main/data/json/$key.json"
 $items=Invoke-RestMethod $web
 if(!$items[0].name){throw "Source indisponible"}
 $items.name | Where-Object {$_ -and $_ -notmatch "[`t`r`n]"} | Sort-Object -Unique | ForEach-Object { "$($categories[$key])`t$_" }
}
$produits=Invoke-RestMethod 'https://dummyjson.com/products?limit=0'
foreach($item in $produits.products){
 if($item.category -eq 'laptops'){$rows+="Portable`t$($item.title)"}
 if($item.category -eq 'tablets'){$rows+="Tablette`t$($item.title)"}
}
[IO.File]::WriteAllLines((Join-Path $PSScriptRoot 'modeles.tsv'),[string[]]$rows,[Text.UTF8Encoding]::new($false))
