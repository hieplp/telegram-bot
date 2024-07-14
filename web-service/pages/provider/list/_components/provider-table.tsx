import Provider from "@/shared/types/provider.t";
import React, {Fragment} from "react";
import DateUtil from "@/shared/utils/date.util";
import Link from "next/link";

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
const ActionGroup = ({providerId}: { providerId: string }) => {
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

interface ProviderTableProps {
  providers: Provider[],
  currentPage: number
}

export default function ProviderTable({
                                        providers,
                                        currentPage
                                      }: ProviderTableProps) {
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
          <th scope="col" className="text-center">Type</th>
          <th scope="col" className="text-center">Status</th>
          <th scope="col" className="text-center">Created Date</th>
          <th scope="col" className="text-center">Action</th>
        </tr>
        </thead>

        {/* ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ */}
        {/* Body */}
        {/* ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ */}
        <tbody>
        {providers?.map((provider, index) => (
          <tr
            className="border-t hover:bg-gray-200 dark:hover:bg-light"
            key={provider.providerId}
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
            <td className="text-center">{provider.name}</td>
            <td className="text-center">{provider.type}</td>
            <td className="text-center">{provider.status}</td>
            <td className="text-center">{DateUtil.toFormattedString(provider.createdAt)}</td>
            <td className="text-center">
              <ActionGroup providerId={provider.providerId}/>
            </td>
          </tr>
        ))}
        </tbody>

      </table>
    </div>
  )
}
