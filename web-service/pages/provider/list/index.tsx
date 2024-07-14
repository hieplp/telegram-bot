import LayoutConst from "@/shared/constants/LayoutConst";
import React, {Fragment, useEffect} from "react";
import Seo from "@/shared/layout-components/seo/seo";
import PageHeader from "@/shared/layout-components/page-header/pageHeader";
import PathConst from "@/shared/constants/PathConst";
import {FullWidthLayout} from "@/shared/layout-components/layout/full-width-layout";
import ProviderTable from "@/pages/provider/list/_components/provider-table";
import SearchBox from "@/pages/provider/list/_components/search-box";
import ToastUtil from "@/shared/utils/toast.util";
import ProviderService from "@/services/provider.service";
import Provider from "@/shared/types/provider.t";
import Pagination from "@/shared/layout-components/pagination";

const ProviderList = () => {

  const [providers, setProviders] = React.useState<Provider[]>([])

  const [totalProviders, setTotalProviders] = React.useState(0)

  const [currentPage, setCurrentPage] = React.useState(1);

  const [loading, setLoading] = React.useState(false);

  useEffect(() => {
    handleSearch();
  }, [currentPage])

  const handleSearch = () => {
    setLoading(true);
    ProviderService.getProviders({
      pageNo: currentPage,
      pageSize: 10
    })
      .then((data) => {
        setProviders(data.list)
        setTotalProviders(data.total)
      })
      .catch((error) => {
        ToastUtil.error("Failed to fetch providers")
      })
      .finally(() => {
        setLoading(false);
      })
  }

  return (
    <Fragment>
      <Seo title={"Providers"}/>
      <PageHeader
        currentPage={"Providers"}
        activePage={"Providers"}
        activePageLink={PathConst.PROVIDER.LIST}
        mainPage={"Provider"}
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
            All Providers
          </div>

          <SearchBox
            refresh={handleSearch}
          />
        </div>

        {/* ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ */}
        {/* Box Body */}
        {/* ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ */}
        <div className="box-body !p-0">
          <ProviderTable
            providers={providers}
            currentPage={currentPage}
          />
        </div>

        {/* ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ */}
        {/* Box Footer */}
        {/* ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ */}
        <div className="box-footer border-t-0">
          <Pagination
            total={totalProviders}
            currentPage={currentPage}
            setCurrentPage={setCurrentPage}
            pageSize={10}
          />
        </div>
      </FullWidthLayout>

    </Fragment>
  )
}

ProviderList.layout = LayoutConst.CONTENT

export default ProviderList
