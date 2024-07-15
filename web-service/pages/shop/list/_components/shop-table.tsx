import React, {Fragment} from "react";
import DateUtil from "@/shared/utils/date.util";
import Link from "next/link";
import Shop from "@/shared/types/shop.t";
import Provider from "@/shared/types/provider.t";

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
const ActionGroup = ({shopId}: { shopId: string }) => {
  return (
    <Fragment>
      <Link aria-label="anchor" href="/components/apps/jobs/job-details/"
            className="ti-btn ti-btn-icon ti-btn-sm ti-btn-primary  me-2">
        <i className="ri-eye-line"></i>
      </Link>
      <Link aria-label="anchor" href="#!"
            className="ti-btn ti-btn-icon ti-btn-sm ti-btn-info  me-2">
        <i className="ri-edit-line"></i>
      </Link>
      <Link aria-label="anchor" href="#!"
            className="ti-btn ti-btn-icon ti-btn-sm ti-btn-danger">
        <i className="ri-delete-bin-line"></i>
      </Link>
    </Fragment>
  )
}

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

interface ProviderCellProps {
  provider?: Provider
}

const ProviderCell = ({provider}: ProviderCellProps) => {
  if (!provider) {
    return <span className="text-danger">No Provider</span>
  }
  return (
    <Link aria-label="anchor" href="#!" className="text-primary">
      {provider.name}
    </Link>
  )
}

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

interface ShopTableProps {
  shops: Shop[],
  currentPage: number
}

export default function ShopTable({
                                    shops,
                                    currentPage
                                  }: ShopTableProps) {
  return (
    <div className="table-responsive">
      <table className="table table-hover whitespace-nowrap min-w-full">

        {/* ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ */}
        {/* Header */}
        {/* ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ */}
        <thead>
        <tr>
          <th scope="row" className="!ps-6">
            <input
              className="form-check-input"
              type="checkbox"
              defaultValue=""
              aria-label="..."
            />
          </th>
          <th scope="col" className="text-center">#</th>
          <th scope="col" className="text-center">Name</th>
          <th scope="col" className="text-center">Provider</th>
          <th scope="col" className="text-center">Status</th>
          <th scope="col" className="text-center">Created Date</th>
          <th scope="col" className="text-center">Action</th>
        </tr>
        </thead>

        {/* ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ */}
        {/* Body */}
        {/* ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ */}
        <tbody>
        {shops?.map((shop, index) => (
          <tr
            className="border-t hover:bg-gray-200 dark:hover:bg-light"
            key={shop.shopId}
          >
            <td className="!ps-6">
              <input
                className="form-check-input"
                type="checkbox"
                aria-label="..."
                defaultValue=""
                defaultChecked
              />
            </td>
            <td className="">{index + 1 + ((currentPage - 1) * 10)}</td>
            <td className="text-center">{shop.name}</td>
            <td className="text-center">
              <ProviderCell provider={shop.provider}/>
            </td>
            <td className="text-center">{shop.status}</td>
            <td className="text-center">{DateUtil.toFormattedString(shop.createdAt)}</td>
            <td className="text-center">
              <ActionGroup shopId={shop.shopId}/>
            </td>
          </tr>
        ))}
        </tbody>

      </table>
    </div>
  )
}
