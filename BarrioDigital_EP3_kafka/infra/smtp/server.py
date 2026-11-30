"""Accept SMTP delivery only for the configured local mailbox."""
import logging
import os
from signal import pause

from aiosmtpd.controller import Controller
from aiosmtpd.handlers import Mailbox


class LocalMailbox(Mailbox):
    async def handle_RCPT(self, server, session, envelope, address, rcpt_options):
        if address.casefold() != recipient:
            return "550 5.1.1 Mailbox does not exist"
        envelope.rcpt_tos.append(address)
        return "250 2.1.5 Recipient accepted"


if __name__ == "__main__":
    logging.basicConfig(level=logging.WARNING)
    recipient = os.environ["SMTP_RECIPIENT"].casefold()
    controller = Controller(LocalMailbox("/mail/inbox"), hostname="0.0.0.0",
                            port=2525, data_size_limit=262144)
    controller.start()
    pause()
