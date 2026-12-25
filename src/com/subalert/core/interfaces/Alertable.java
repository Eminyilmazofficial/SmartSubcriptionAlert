    package com.subalert.core.interfaces;

    public interface Alertable {

        /**
         *  Checks the alert is due or not.
        */
        boolean isAlertDue();

        /**
         * Getting how many days left.
         *
         * Negative numbers  represent how many days passed the payment date.
         *
         * Zero represents today.
         *
         * Method does not check active/passive status .
         */
        long getDaysRemaining();

    }
