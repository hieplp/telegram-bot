import React, {Fragment, useEffect} from "react";
import Seo from "@/shared/layout-components/seo/seo";
import PageHeader from "@/shared/layout-components/page-header/pageHeader";
import LayoutConst from "@/shared/constants/LayoutConst";
import {FullWidthLayout} from "@/shared/layout-components/layout/full-width-layout";
import SearchBox from "@/pages/proxy/list/_components/search-box";
import ProxyTable from "@/pages/proxy/list/_components/proxy-table";
import Pagination from "@/shared/layout-components/pagination";
import PathConst from "@/shared/constants/PathConst";
import ProxyService from "@/services/proxy.service";
import ToastUtil from "@/shared/utils/toast.util";
import Proxy from "@/shared/types/proxy.t";

const ProxyList = () => {

  const [totalProxies, setTotalProxies] = React.useState(100)

  const [currentPage, setCurrentPage] = React.useState(1);

  const [proxies, setProxies] = React.useState<Proxy[]>([])

  const [loading, setLoading] = React.useState(false);

  useEffect(() => {
    handleSearch();
  }, [currentPage])

  const handleSearch = () => {
    setLoading(true);
    ProxyService.getProxies({
      pageNo: currentPage,
      pageSize: 10
    })
      .then((data) => {
        setProxies(data.list)
        setTotalProxies(data.total)
      })
      .catch((error) => {
        ToastUtil.error("Failed to fetch proxies")
      })
      .finally(() => {
        setLoading(false);
      })
  }

  return (
    <Fragment>
      <Seo title={"Proxies"}/>
      <PageHeader
        currentPage={"Proxies"}
        activePage={"Proxies"}
        activePageLink={PathConst.PROXY.LIST}
        mainPage={"Proxy"}
      />

      {/* ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ */}
      {/* Page Content */}
      {/* ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ */}
      <FullWidthLayout>

        {/* ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ */}
        {/* Box Header */}
        {/* ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ */}
        <div className="box-header justify-between">
          <div className="box-title">
            All Proxies
          </div>

          <SearchBox
            refresh={handleSearch}
          />
        </div>

        {/* ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ */}
        {/* Box Body */}
        {/* ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ */}
        <div className="box-body !p-0">
          <ProxyTable
            proxies={proxies}
            currentPage={currentPage}
          />
        </div>

        {/* ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ */}
        {/* Box Footer */}
        {/* ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ */}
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
