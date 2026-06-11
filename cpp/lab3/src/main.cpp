#include "mainwindow.h"

#include <QApplication>

int main(int argc, char *argv[])
{
	QApplication a(argc, argv);

	QString path;
	if (argc > 1)
		path = QString(argv[1]);

	MainWindow w(nullptr, path);
	w.show();
	return a.exec();
}
