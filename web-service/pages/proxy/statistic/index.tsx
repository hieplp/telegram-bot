import LayoutConst from "@/shared/constants/LayoutConst";
import Seo from "@/shared/layout-components/seo/seo";
import PageHeader from "@/shared/layout-components/page-header/pageHeader";
import PathConst from "@/shared/constants/PathConst";
import React, {Fragment} from "react";
import StatisticWidget from "@/pages/proxy/statistic/_components/StatisticWidget";
import ProxyCircleChart from "@/pages/proxy/statistic/_components/ProxyCircleChart";
import ProxyColumnChart from "@/pages/proxy/statistic/_components/ProxyColumnChart";

const ProxyStatistic = () => {

  const [totalProxies, setTotalProxies] = React.useState(100);

  const [totalActiveProxies, setTotalActiveProxies] = React.useState(100);

  const [totalInactiveProxies, setTotalInactiveProxies] = React.useState(100);

  const [totalExpiredProxies, setTotalExpiredProxies] = React.useState(100);

  const [totalSoonToExpireProxies, setTotalSoonToExpireProxies] = React.useState(100);

  return (
    <Fragment>
      <Seo title={"Proxy Statistic"}/>
      <PageHeader
        currentPage={"Statistic"}
        activePage={"Proxies"}
        activePageLink={PathConst.PROXY.LIST}
        mainPage={"Statistic"}
      />

      <div className="grid grid-cols-3 gap-2">

        <StatisticWidget
          title={"All"}
          value={totalProxies}
          icon={"ri-cloud-fill"}
          iconClassName={"bg-primary/10 !text-primary"}
        />

        <StatisticWidget
          title={"Active"}
          value={totalActiveProxies}
          icon={"ri-heart-fill"}
          iconClassName={"bg-success/10 !text-success"}
        />

        <StatisticWidget
          title={"Inactive"}
          value={totalInactiveProxies}
          icon={"ri-dislike-fill"}
          iconClassName={"bg-danger/10 !text-danger"}
        />

        <StatisticWidget
          title={"Soon To Expire"}
          value={totalSoonToExpireProxies}
          icon={"ri-feedback-fill"}
          iconClassName={"bg-warning/10 !text-warning"}
        />

        <StatisticWidget
          title={"Expired"}
          value={totalExpiredProxies}
          icon={"ri-chat-off-fill"}
          iconClassName={"bg-danger/10 !text-danger"}
        />

      </div>

      <div className="grid grid-cols-2 gap-x-2">
        <ProxyCircleChart/>
        <ProxyColumnChart/>
      </div>


    </Fragment>
  )
}

ProxyStatistic.layout = LayoutConst.CONTENT;

export default ProxyStatistic;
