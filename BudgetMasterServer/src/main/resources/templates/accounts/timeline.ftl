<html>
    <head>
        <#import "../helpers/header.ftl" as header>
        <@header.globals/>
        <@header.header "BudgetMaster - ${locale.getString('account.timeline.title')}"/>
        <#import "/spring.ftl" as s>
    </head>
    <@header.body>
        <#import "../helpers/navbar.ftl" as navbar>
        <@navbar.navbar "accounts" settings/>

        <main>
            <div class="card main-card background-color">
                <div class="container">
                    <div class="section center-align">
                        <div class="headline"><i class="material-icons">date_range</i> ${locale.getString("account.timeline.title")}</div>
                    </div>
                </div>

                <@header.content>
                    <br>
                    <div class="center-align"><@header.buttonLink url='/accounts' icon='arrow_back' localizationKey='account.timeline.back' id='button-account-timeline-back'/></div>
                    <br>

                    <#if timelineRows?size == 0>
                        <div class="headline center-align">${locale.getString("account.timeline.placeholder")}</div>
                    <#else>
                        <div class="container-chart">
                            <div id="account-timeline-chart"></div>
                        </div>

                        <br>

                        <div class="container account-container">
                            <div class="row" id="account-timeline-summary">
                                <div class="col s12 m6 l4 offset-l2">
                                    <div class="card-panel background-grey text-black account-timeline-summary-card">
                                        ${locale.getString("account.timeline.summary.numberOfActive")}: <span class="account-timeline-summary-value">${timelineNumberOfActive?c}</span>
                                    </div>
                                </div>
                                <div class="col s12 m6 l4">
                                    <div class="card-panel background-grey text-black account-timeline-summary-card">
                                        ${locale.getString("account.timeline.summary.totalActiveAmount")}: <span class="account-timeline-summary-value">${timelineTotalActiveAmount}</span>
                                    </div>
                                </div>
                            </div>

                            <table class="bordered responsive-table" id="account-timeline-table">
                                <thead>
                                    <tr>
                                        <th>${locale.getString("account.new.label.name")}</th>
                                        <th>${locale.getString("account.timeline.column.amount")}</th>
                                        <th>${locale.getString("account.new.label.interestRate")}</th>
                                        <th>${locale.getString("account.new.label.startDate")}</th>
                                        <th>${locale.getString("account.new.label.endDate")}</th>
                                        <th>${locale.getString("account.timeline.column.status")}</th>
                                        <th>${locale.getString("account.timeline.column.expectedInterest")}</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <#list timelineRows as row>
                                        <tr class="account-timeline-row">
                                            <td>${row.name()}</td>
                                            <td><#if row.amount()?has_content>${row.amount()}<#else>-</#if></td>
                                            <td><#if row.interestRate()?has_content>${row.interestRate()}<#else>-</#if></td>
                                            <td>${row.startDate()}</td>
                                            <td>${row.endDate()}</td>
                                            <td><span class="account-timeline-status" style="background-color: var(${row.status().getColorVariable()}); color: ${row.status().getFontColor()};">${locale.getString(row.status().getLocalizationKey())}</span></td>
                                            <td><#if row.expectedInterest()?has_content>${row.expectedInterest()}<#else>-</#if></td>
                                        </tr>
                                    </#list>
                                </tbody>
                            </table>
                        </div>
                    </#if>
                </@header.content>
            </div>
        </main>

        <script>
            timelineData = ${timelineChartData};
            timelineToday = "${today.toString()}";
            timelineTodayLabel = "${locale.getString("account.timeline.today")}";
        </script>

        <!--  Scripts-->
        <#import "../helpers/scripts.ftl" as scripts>
        <@scripts.scripts/>
        <script src="<@s.url '/js/libs/plotly.min.js'/>"></script>
        <script src="<@s.url '/js/accountTimeline.js'/>"></script>
    </@header.body>
</html>
