import React, {Fragment} from "react";
import Seo from "@/shared/layout-components/seo/seo";
import PageHeader from "@/shared/layout-components/page-header/pageHeader";
import LayoutConst from "@/shared/constants/LayoutConst";
import {FullWidthLayout} from "@/shared/layout-components/layout/full-width-layout";
import SearchBox from "@/pages/proxy/list/_components/search-box";
import ProxyTable from "@/pages/proxy/list/_components/proxy-table";
import Pagination from "@/shared/layout-components/pagination";
import PathConst from "@/shared/constants/PathConst";

const ProxyList = () => {

  const [totalProxies, setTotalProxies] = React.useState(100)

  const [currentPage, setCurrentPage] = React.useState(1);

  return (
    <Fragment>
      <Seo title={"Proxy list"}/>
      <PageHeader
        currentPage={"Proxy list"}
        activePage={"Proxy list"}
        activePageLink={PathConst.PROXY.LIST}
        mainPage={"Proxy"}
      />

      <FullWidthLayout>
        <div className="box-header justify-between">
          <div className="box-title">
            All Proxies List
          </div>

          <SearchBox/>
        </div>

        <div className="box-body !p-0">
          <ProxyTable/>
        </div>

        <div className="box-footer border-t-0">
          <Pagination
            total={totalProxies}
            currentPage={currentPage}
            setCurrentPage={setCurrentPage}
            pageSize={10}
          />
        </div>
      </FullWidthLayout>

    </Fragment>
  )
}

ProxyList.layout = LayoutConst.CONTENT

export default ProxyList
