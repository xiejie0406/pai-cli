param(
    [string]$Query = "AI product research Agent",
    [int]$TimeoutSec = 20
)

$ErrorActionPreference = "Continue"
$UserAgent = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0 Safari/537.36"

function Encode-Query([string]$Text) {
    return [System.Uri]::EscapeDataString($Text)
}

function New-ProbeTarget([string]$Name, [string]$Url, [string]$Tier, [string]$Use) {
    return [pscustomobject]@{
        Name = $Name
        Url = $Url
        Tier = $Tier
        Use = $Use
    }
}

$EncodedQuery = Encode-Query $Query
$Targets = @(
    (New-ProbeTarget -Name "Baidu Web Search" -Url "https://www.baidu.com/s?wd=$EncodedQuery" -Tier "search-engine-page" -Use "discovery"),
    (New-ProbeTarget -Name "Google Web Search" -Url "https://www.google.com/search?q=$EncodedQuery" -Tier "search-engine-page" -Use "discovery"),
    (New-ProbeTarget -Name "Bing Web Search" -Url "https://www.bing.com/search?q=$EncodedQuery" -Tier "search-engine-page" -Use "discovery"),
    (New-ProbeTarget -Name "DuckDuckGo HTML" -Url "https://duckduckgo.com/html/?q=$EncodedQuery" -Tier "search-engine-page" -Use "discovery"),
    (New-ProbeTarget -Name "Sogou WeChat Search" -Url "https://weixin.sogou.com/weixin?type=2&query=$EncodedQuery" -Tier "vertical-search-page" -Use "wechat-discovery"),
    (New-ProbeTarget -Name "Zhihu Search" -Url "https://www.zhihu.com/search?type=content&q=$EncodedQuery" -Tier "community-search-page" -Use "community-discovery"),
    (New-ProbeTarget -Name "Xiaohongshu Search" -Url "https://www.xiaohongshu.com/search_result?keyword=$EncodedQuery&type=51" -Tier "community-search-page" -Use "social-signal"),
    (New-ProbeTarget -Name "Bilibili Search" -Url "https://search.bilibili.com/all?keyword=$EncodedQuery" -Tier "community-search-page" -Use "video-signal"),
    (New-ProbeTarget -Name "36Kr Search" -Url "https://36kr.com/search/articles/$EncodedQuery" -Tier "media-search-page" -Use "media-discovery"),
    (New-ProbeTarget -Name "Product Hunt Search" -Url "https://www.producthunt.com/search?q=$EncodedQuery" -Tier "product-directory-page" -Use "product-discovery"),
    (New-ProbeTarget -Name "GitHub Search" -Url "https://github.com/search?q=$EncodedQuery&type=repositories" -Tier "code-directory-page" -Use "repo-discovery"),
    (New-ProbeTarget -Name "Brave Search API Docs" -Url "https://brave.com/search/api/" -Tier "api-doc-page" -Use "search-api"),
    (New-ProbeTarget -Name "Tavily Pricing" -Url "https://www.tavily.com/pricing" -Tier "api-doc-page" -Use "search-api"),
    (New-ProbeTarget -Name "Exa Pricing" -Url "https://exa.ai/pricing" -Tier "api-doc-page" -Use "search-api"),
    (New-ProbeTarget -Name "Firecrawl Pricing" -Url "https://www.firecrawl.dev/pricing" -Tier "api-doc-page" -Use "crawler-api"),
    (New-ProbeTarget -Name "Jina Reader Test" -Url "https://r.jina.ai/http://example.com" -Tier "reader-service" -Use "url-read")
)

$SignalPatterns = @(
    "captcha",
    "verify",
    "login",
    "signin",
    "passport",
    "security",
    "risk",
    "blocked",
    "forbidden",
    "window.__INITIAL_STATE__",
    "search"
)

function Get-Verdict([string]$Status, [int]$Bytes, [string]$Signals, [string]$Tier, [string]$Use) {
    if ($Status -eq "ERR") {
        return "blocked"
    }
    if ($Status -eq "401" -or $Status -eq "403" -or $Status -eq "429") {
        return "blocked"
    }
    if ($Bytes -lt 2000) {
        return "weak"
    }
    if ($Use -match "search-api|crawler-api|url-read" -or $Tier -eq "api-doc-page") {
        return "usable"
    }
    if ($Signals -match "captcha|verify|passport|security|risk|blocked|forbidden") {
        return "risky"
    }
    return "usable"
}

$Rows = foreach ($Target in $Targets) {
    try {
        $Response = Invoke-WebRequest `
            -Uri $Target.Url `
            -Headers @{
                "User-Agent" = $UserAgent
                "Accept-Language" = "zh-CN,zh;q=0.9,en;q=0.8"
            } `
            -MaximumRedirection 5 `
            -TimeoutSec $TimeoutSec `
            -UseBasicParsing

        $Html = [string]$Response.Content
        $Title = ""
        if ($Html -match "<title[^>]*>(.*?)</title>") {
            $Title = ($matches[1] -replace "\s+", " ").Trim()
        }

        $Signals = @()
        foreach ($Pattern in $SignalPatterns) {
            if ($Html -match $Pattern) {
                $Signals += $Pattern
            }
        }

        [pscustomobject]@{
            Channel = $Target.Name
            Tier = $Target.Tier
            Use = $Target.Use
            Status = [int]$Response.StatusCode
            Bytes = $Html.Length
            Verdict = Get-Verdict -Status ([string][int]$Response.StatusCode) -Bytes $Html.Length -Signals ($Signals -join ", ") -Tier $Target.Tier -Use $Target.Use
            Title = $Title
            Signals = ($Signals -join ", ")
            FinalUrl = $Response.BaseResponse.ResponseUri.AbsoluteUri
        }
    } catch {
        [pscustomobject]@{
            Channel = $Target.Name
            Tier = $Target.Tier
            Use = $Target.Use
            Status = "ERR"
            Bytes = 0
            Verdict = "blocked"
            Title = $_.Exception.Message
            Signals = ""
            FinalUrl = $Target.Url
        }
    }
}

$Rows | Format-Table -AutoSize -Wrap
