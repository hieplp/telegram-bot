import React, {Fragment, useMemo} from "react";
import DateUtil from "@/shared/utils/date.util";
import Link from "next/link";
import GameStatus from "@/shared/constants/GameStatus";
import Game from "@/shared/types/game.t";
import GameType from "@/shared/constants/GameType";

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
const ActionGroup = ({gameId}: { gameId?: string }) => {
  return (
    <Fragment>
      {/*<Link*/}
      {/*  aria-label="anchor"*/}
      {/*  href="/components/apps/jobs/job-details/"*/}
      {/*  className="ti-btn ti-btn-icon ti-btn-sm ti-btn-primary me-2"*/}
      {/*>*/}
      {/*  <i className="ri-eye-line"></i>*/}
      {/*</Link>*/}

      <Link
        aria-label="anchor"
        href={`/game/${gameId}/profile`}
        className="ti-btn ti-btn-icon ti-btn-sm ti-btn-primary me-2"
      >
        <i className="ri-user-line"></i>
      </Link>

      {/*<Link*/}
      {/*  aria-label="anchor"*/}
      {/*  href="#!"*/}
      {/*  className="ti-btn ti-btn-icon ti-btn-sm ti-btn-info me-2"*/}
      {/*>*/}
      {/*  <i className="ri-edit-line"></i>*/}
      {/*</Link>*/}
      {/*<Link*/}
      {/*  aria-label="anchor"*/}
      {/*  href="#!"*/}
      {/*  className="ti-btn ti-btn-icon ti-btn-sm ti-btn-danger"*/}
      {/*>*/}
      {/*  <i className="ri-delete-bin-line"></i>*/}
      {/*</Link>*/}
    </Fragment>
  )
}

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

const StatusCell = ({status}: { status?: string }) => {
  const color = useMemo(() => {
    if (status === GameStatus.ACTIVE) {
      return "text-success bg-success/10"
    } else if (status === GameStatus.INACTIVE) {
      return "text-danger bg-danger/10"
    } else {
      return "text-warning bg-warning/10"
    }
  }, [status])

  return (
    <span className={"badge text-md py-1 " + color}>
      {status}
    </span>
  )
}

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

const TypeCell = ({type}: { type?: string }) => {
  const color = useMemo(() => {
    if (type === GameType.TELEGRAM) {
      return "text-success bg-success/10"
    } else {
      return "text-warning bg-warning/10"
    }
  }, [type])

  return (
    <span className={"badge text-md py-1 " + color}>
      {type}
    </span>
  )
}

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

interface GameTableProps {
  games: Game[],
  currentPage: number
}

export default function GameTable({
                                    games,
                                    currentPage
                                  }: GameTableProps) {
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
          <th scope="col" className="text-center">Status</th>
          <th scope="col" className="text-center">Type</th>
          <th scope="col" className="text-center">Created Date</th>
          <th scope="col" className="text-center">Action</th>
        </tr>
        </thead>

        {/* ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ */}
        {/* Body */}
        {/* ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ */}
        <tbody>
        {games?.map((game, index) => (
          <tr
            className="border-t hover:bg-gray-200 dark:hover:bg-light"
            key={game.gameId}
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
            <td className="text-center">{game.name}</td>
            <td className="text-center">
              <StatusCell status={game.status}/>
            </td>
            <td className="text-center">
              <TypeCell type={game.type}/>
            </td>
            <td className="text-center">{DateUtil.toFormattedString(game.createdAt)}</td>
            <td className="text-center">
              <ActionGroup gameId={game.gameId}/>
            </td>
          </tr>
        ))}
        </tbody>

      </table>
    </div>
  )
}
