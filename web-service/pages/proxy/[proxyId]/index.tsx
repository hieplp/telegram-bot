import Seo from "@/shared/layout-components/seo/seo";
import PageHeader from "@/shared/layout-components/page-header/pageHeader";
import PathConst from "@/shared/constants/PathConst";
import React, {Fragment, useEffect, useState} from "react";
import LayoutConst from "@/shared/constants/LayoutConst";
import OverviewProxy from "@/pages/proxy/[proxyId]/_components/OverviewProxy";
import Proxy from "@/shared/types/proxy.t";
import {useRouter} from "next/router";
import ProxyService from "@/services/proxy.service";
import ToastUtil from "@/shared/utils/toast.util";
import ProfileTableWidget from "@/pages/proxy/[proxyId]/_components/ProfileTableWidget";

const ProxyDetail = () => {

  const [proxy, setProxy] = useState<Proxy>()

  const [loading, setLoading] = useState(false);

  const router = useRouter();

  const proxyId = router.query.proxyId as string;

  useEffect(() => {
    if (!proxyId || loading) {
      return;
    }

    setLoading(true);
    ProxyService.getProxy(proxyId)
      .then((data) => setProxy(data))
      .catch((error) => ToastUtil.error(error))
      .finally(() => setLoading(false))
  }, [proxyId]);

  return (
    <Fragment>
      <Seo title={"Proxy"}/>
      <PageHeader
        currentPage={"Proxy"}
        activePage={"Proxies"}
        mainPage={"Proxy"}
        activePageLink={PathConst.PROXY.LIST}
      />

      {proxy && (
        <Fragment>
          <OverviewProxy proxy={proxy}/>
          <ProfileTableWidget proxyId={proxyId}/>
        </Fragment>
      )}

    </Fragment>
  )
}

ProxyDetail.layout = LayoutConst.CONTENT

export default ProxyDetail;
