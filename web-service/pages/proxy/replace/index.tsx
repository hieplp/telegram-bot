import LayoutConst from "@/shared/constants/LayoutConst";
import Seo from "@/shared/layout-components/seo/seo";
import PageHeader from "@/shared/layout-components/page-header/pageHeader";
import PathConst from "@/shared/constants/PathConst";
import React, {Fragment} from "react";
import ReplaceForm from "@/pages/proxy/replace/_components/ReplaceForm";
import ReplaceProxyData from "@/pages/proxy/replace/_types/ReplaceProxyData";
import ProxyTable from "@/pages/proxy/replace/_components/ProxyTable";
import {FullWidthLayout} from "@/shared/layout-components/layout/full-width-layout";
import ProxyService from "@/services/proxy.service";
import ToastUtil from "@/shared/utils/toast.util";

const ProxyReplace = () => {

  const [proxies, setProxies] = React.useState<ReplaceProxyData[]>([])

  const [loading, setLoading] = React.useState(false);

  const handleReplace = () => {
    setLoading(true);
    ProxyService.replace(proxies)
      .then(() => {
        ToastUtil.success("Proxies replaced successfully")
      })
      .catch((error) => console.error(error))
      .finally(() => setLoading(false));
  }

  return (
    <Fragment>
      <Seo title={"Proxies"}/>
      <PageHeader
        currentPage={"Proxies"}
        activePage={"Proxies"}
        activePageLink={PathConst.PROXY.LIST}
        mainPage={"Replace"}
      />

      <ReplaceForm
        updateForm={setProxies}
      />

      <FullWidthLayout>

        <div className="box-header justify-between">
          <div className="box-title">
            Proxies
          </div>

          <button
            className="ti-btn ti-btn-primary-full !py-1 !px-2 !text-[0.75rem]"
            onClick={handleReplace}
          >
            <i className="ri-refresh-line align-middle"></i>
            Replace
          </button>
        </div>

        <div className="box-body !p-0">
          <ProxyTable proxies={proxies}/>
        </div>

      </FullWidthLayout>

    </Fragment>
  )
}

ProxyReplace.layout = LayoutConst.CONTENT;

export default ProxyReplace;
