import LayoutConst from "@/shared/constants/LayoutConst";
import Seo from "@/shared/layout-components/seo/seo";
import PageHeader from "@/shared/layout-components/page-header/pageHeader";
import PathConst from "@/shared/constants/PathConst";
import React, {Fragment, useEffect, useState} from "react";
import StatisticWidget from "@/pages/proxy/statistic/_components/StatisticWidget";
import ProxyCircleChart from "@/pages/proxy/statistic/_components/ProxyCircleChart";
import ProxyColumnChart from "@/pages/proxy/statistic/_components/ProxyColumnChart";
import ProxyService, {ProxyStatisticRes} from "@/services/proxy.service";
import ToastUtil from "@/shared/utils/toast.util";
import ProxyTableWidget from "@/pages/proxy/statistic/_components/ProxyTableWidget";

const ProxyStatistic = () => {

  const [statistic, setStatistic] = useState<ProxyStatisticRes>({
    total: 0,
    active: 0,
    inactive: 0,
    expired: 0,
    soonExpired: 0
  });

  const [loading, setLoading] = useState(false);

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  useEffect(() => {
    setLoading(true);
    ProxyService.getStatistic()
      .then((res) => {
        setStatistic(res);
      })
      .catch((err) => ToastUtil.error(err))
      .finally(() => setLoading(false));
  }, []);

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
          value={statistic.total}
          icon={"ri-cloud-fill"}
          iconClassName={"bg-primary/10 !text-primary"}
        />

        <StatisticWidget
          title={"Active"}
          value={statistic.active}
          icon={"ri-heart-fill"}
          iconClassName={"bg-success/10 !text-success"}
        />

        <StatisticWidget
          title={"Inactive"}
          value={statistic.inactive}
          icon={"ri-dislike-fill"}
          iconClassName={"bg-danger/10 !text-danger"}
        />

        <StatisticWidget
          title={"Soon To Expire"}
          value={statistic.soonExpired}
          icon={"ri-feedback-fill"}
          iconClassName={"bg-warning/10 !text-warning"}
        />

        <StatisticWidget
          title={"Expired"}
          value={statistic.expired}
          icon={"ri-chat-off-fill"}
          iconClassName={"bg-danger/10 !text-danger"}
        />

      </div>

      <div className="grid grid-cols-2 gap-x-2">
        <ProxyCircleChart statistic={statistic}/>
        <ProxyColumnChart statistic={statistic}/>
      </div>

      <ProxyTableWidget/>

    </Fragment>
  )
}

ProxyStatistic.layout = LayoutConst.CONTENT;

export default ProxyStatistic;
