import LayoutConst from "@/shared/constants/LayoutConst";
import React, {Fragment, useEffect, useState} from "react";
import Seo from "@/shared/layout-components/seo/seo";
import PageHeader from "@/shared/layout-components/page-header/pageHeader";
import PathConst from "@/shared/constants/PathConst";
import {FullWidthLayout} from "@/shared/layout-components/layout/full-width-layout";
import SearchBox from "@/pages/provider/list/_components/search-box";
import ToastUtil from "@/shared/utils/toast.util";
import Pagination from "@/shared/layout-components/pagination";
import Shop from "@/shared/types/shop.t";
import ShopService from "@/services/shop.service";
import ShopTable from "@/pages/shop/list/_components/shop-table";

const ShopList = () => {

  const [shops, setShops] = useState<Shop[]>([])

  const [totalShops, setTotalShops] = useState(0)

  const [currentPage, setCurrentPage] = useState(1);

  const [loading, setLoading] = useState(false);

  useEffect(() => {
    handleSearch();
  }, [currentPage])

  const handleSearch = () => {
    setLoading(true);
    ShopService.getShops({
      pageNo: currentPage,
      pageSize: 10
    })
      .then((data) => {
        setShops(data.list)
        setTotalShops(data.total)
      })
      .catch((error) => {
        ToastUtil.error("Failed to fetch shops")
      })
      .finally(() => {
        setLoading(false);
      })
  }

  return (
    <Fragment>
      <Seo title={"Shops"}/>
      <PageHeader
        currentPage={"Shops"}
        activePage={"Shops"}
        activePageLink={PathConst.SHOP.LIST}
        mainPage={"Shop"}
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
            All shops
          </div>

          <SearchBox
            refresh={handleSearch}
          />
        </div>

        {/* ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ */}
        {/* Box Body */}
        {/* ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ */}
        <div className="box-body !p-0">
          <ShopTable
            shops={shops}
            currentPage={currentPage}
          />
        </div>

        {/* ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ */}
        {/* Box Footer */}
        {/* ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ */}
        <div className="box-footer border-t-0">
          <Pagination
            total={totalShops}
            currentPage={currentPage}
            setCurrentPage={setCurrentPage}
            pageSize={10}
          />
        </div>
      </FullWidthLayout>

    </Fragment>
  )
}

ShopList.layout = LayoutConst.CONTENT

export default ShopList
